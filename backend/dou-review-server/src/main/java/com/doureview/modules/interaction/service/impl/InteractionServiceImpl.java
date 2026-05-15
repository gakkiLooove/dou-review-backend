package com.doureview.modules.interaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.common.util.SecurityUtil;
import com.doureview.events.DomainEvent;
import com.doureview.events.DomainEventPublisher;
import com.doureview.events.DomainEventTypes;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.SysUserMapper;
import com.doureview.modules.interaction.entity.ReviewFavorite;
import com.doureview.modules.interaction.entity.ReviewLike;
import com.doureview.modules.interaction.entity.UserFollow;
import com.doureview.modules.interaction.mapper.ReviewFavoriteMapper;
import com.doureview.modules.interaction.mapper.ReviewLikeMapper;
import com.doureview.modules.interaction.mapper.UserFollowMapper;
import com.doureview.modules.interaction.service.InteractionService;
import com.doureview.modules.notification.service.NotificationService;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.entity.ReviewStat;
import com.doureview.modules.review.mapper.ReviewMapper;
import com.doureview.modules.review.mapper.ReviewStatMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InteractionServiceImpl implements InteractionService {

    private static final int NOT_DELETED = 0;
    private static final int REVIEW_APPROVED = 1;

    private final ReviewLikeMapper reviewLikeMapper;
    private final ReviewFavoriteMapper reviewFavoriteMapper;
    private final UserFollowMapper userFollowMapper;
    private final ReviewMapper reviewMapper;
    private final ReviewStatMapper reviewStatMapper;
    private final SysUserMapper sysUserMapper;
    private final NotificationService notificationService;
    private final CacheService cacheService;
    private final DomainEventPublisher domainEventPublisher;

    public InteractionServiceImpl(ReviewLikeMapper reviewLikeMapper,
                                  ReviewFavoriteMapper reviewFavoriteMapper,
                                  UserFollowMapper userFollowMapper,
                                  ReviewMapper reviewMapper,
                                  ReviewStatMapper reviewStatMapper,
                                  SysUserMapper sysUserMapper,
                                  NotificationService notificationService,
                                  CacheService cacheService,
                                  DomainEventPublisher domainEventPublisher) {
        this.reviewLikeMapper = reviewLikeMapper;
        this.reviewFavoriteMapper = reviewFavoriteMapper;
        this.userFollowMapper = userFollowMapper;
        this.reviewMapper = reviewMapper;
        this.reviewStatMapper = reviewStatMapper;
        this.sysUserMapper = sysUserMapper;
        this.notificationService = notificationService;
        this.cacheService = cacheService;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeReview(Long reviewId) {
        Long userId = SecurityUtil.currentUserId();
        Review review = requireApprovedReview(reviewId);
        ReviewLike existed = reviewLikeMapper.selectOne(new LambdaQueryWrapper<ReviewLike>()
                .eq(ReviewLike::getReviewId, reviewId)
                .eq(ReviewLike::getUserId, userId));
        if (existed != null) {
            return true;
        }
        ReviewLike like = new ReviewLike();
        like.setReviewId(reviewId);
        like.setUserId(userId);
        reviewLikeMapper.insert(like);
        ensureStat(reviewId);
        reviewStatMapper.update(null, new LambdaUpdateWrapper<ReviewStat>()
                .eq(ReviewStat::getReviewId, reviewId)
                .setSql("like_count = like_count + 1"));
        afterInteraction(review, userId, "LIKE");
        notifyReviewOwner(review, userId, "interaction", "收到新的点赞", "你的影评收到了一次点赞");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlikeReview(Long reviewId) {
        Long userId = SecurityUtil.currentUserId();
        int deleted = reviewLikeMapper.delete(new LambdaQueryWrapper<ReviewLike>()
                .eq(ReviewLike::getReviewId, reviewId)
                .eq(ReviewLike::getUserId, userId));
        if (deleted > 0) {
            reviewStatMapper.update(null, new LambdaUpdateWrapper<ReviewStat>()
                    .eq(ReviewStat::getReviewId, reviewId)
                    .setSql("like_count = GREATEST(like_count - 1, 0)"));
            publishInteraction(reviewId, null, userId, "UNLIKE");
            cacheService.delete(CacheKeys.reviewDetail(reviewId), CacheKeys.recommendations(userId));
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean favoriteReview(Long reviewId) {
        Long userId = SecurityUtil.currentUserId();
        Review review = requireApprovedReview(reviewId);
        ReviewFavorite existed = reviewFavoriteMapper.selectOne(new LambdaQueryWrapper<ReviewFavorite>()
                .eq(ReviewFavorite::getReviewId, reviewId)
                .eq(ReviewFavorite::getUserId, userId));
        if (existed != null) {
            return true;
        }
        ReviewFavorite favorite = new ReviewFavorite();
        favorite.setReviewId(reviewId);
        favorite.setUserId(userId);
        reviewFavoriteMapper.insert(favorite);
        ensureStat(reviewId);
        reviewStatMapper.update(null, new LambdaUpdateWrapper<ReviewStat>()
                .eq(ReviewStat::getReviewId, reviewId)
                .setSql("favorite_count = favorite_count + 1"));
        afterInteraction(review, userId, "FAVORITE");
        notifyReviewOwner(review, userId, "interaction", "收到新的收藏", "你的影评被用户收藏");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unfavoriteReview(Long reviewId) {
        Long userId = SecurityUtil.currentUserId();
        int deleted = reviewFavoriteMapper.delete(new LambdaQueryWrapper<ReviewFavorite>()
                .eq(ReviewFavorite::getReviewId, reviewId)
                .eq(ReviewFavorite::getUserId, userId));
        if (deleted > 0) {
            reviewStatMapper.update(null, new LambdaUpdateWrapper<ReviewStat>()
                    .eq(ReviewStat::getReviewId, reviewId)
                    .setSql("favorite_count = GREATEST(favorite_count - 1, 0)"));
            publishInteraction(reviewId, null, userId, "UNFAVORITE");
            cacheService.delete(CacheKeys.reviewDetail(reviewId), CacheKeys.recommendations(userId));
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean followUser(Long followingId) {
        Long followerId = SecurityUtil.currentUserId();
        if (followerId.equals(followingId)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Cannot follow yourself");
        }
        SysUser target = sysUserMapper.selectById(followingId);
        if (target == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "User not found");
        }
        UserFollow existed = userFollowMapper.selectOne(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFollowingId, followingId));
        if (existed != null) {
            return true;
        }
        UserFollow follow = new UserFollow();
        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        userFollowMapper.insert(follow);
        notificationService.createNotification(followingId, "interaction", "收到新的关注", "有用户关注了你", "USER", followerId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unfollowUser(Long followingId) {
        Long followerId = SecurityUtil.currentUserId();
        userFollowMapper.delete(new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFollowingId, followingId));
        return false;
    }

    private Review requireApprovedReview(Long reviewId) {
        Review review = reviewMapper.selectOne(new LambdaQueryWrapper<Review>()
                .eq(Review::getId, reviewId)
                .eq(Review::getStatus, REVIEW_APPROVED)
                .eq(Review::getIsDeleted, NOT_DELETED));
        if (review == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Review not found");
        }
        return review;
    }

    private void ensureStat(Long reviewId) {
        ReviewStat stat = reviewStatMapper.selectOne(new LambdaQueryWrapper<ReviewStat>().eq(ReviewStat::getReviewId, reviewId));
        if (stat != null) {
            return;
        }
        stat = new ReviewStat();
        stat.setReviewId(reviewId);
        stat.setLikeCount(0L);
        stat.setFavoriteCount(0L);
        stat.setCommentCount(0L);
        reviewStatMapper.insert(stat);
    }

    private void notifyReviewOwner(Review review, Long actorId, String type, String title, String content) {
        if (review.getUserId() != null && !review.getUserId().equals(actorId)) {
            notificationService.createNotification(review.getUserId(), type, title, content, "REVIEW", review.getId());
        }
    }

    private void afterInteraction(Review review, Long actorId, String action) {
        cacheService.delete(CacheKeys.reviewDetail(review.getId()), CacheKeys.recommendations(actorId));
        publishInteraction(review.getId(), review.getMovieId(), actorId, action);
    }

    private void publishInteraction(Long reviewId, Long movieId, Long actorId, String action) {
        DomainEvent event = DomainEvent.of(DomainEventTypes.INTERACTION_CHANGED);
        event.setReviewId(reviewId);
        event.setMovieId(movieId);
        event.setActorId(actorId);
        event.setAction(action);
        domainEventPublisher.publishAfterCommit(event);
    }
}
