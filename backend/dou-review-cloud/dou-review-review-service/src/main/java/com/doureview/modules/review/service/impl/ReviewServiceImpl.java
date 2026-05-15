package com.doureview.modules.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.doureview.common.api.PageVO;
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
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.moderation.dto.ModerateReviewDTO;
import com.doureview.modules.moderation.entity.SensitiveWord;
import com.doureview.modules.moderation.mapper.SensitiveWordMapper;
import com.doureview.modules.notification.service.NotificationService;
import com.doureview.modules.review.dto.CreateCommentDTO;
import com.doureview.modules.review.dto.CreateReviewDTO;
import com.doureview.modules.review.dto.ReviewQueryDTO;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.entity.ReviewComment;
import com.doureview.modules.review.entity.ReviewContent;
import com.doureview.modules.review.entity.ReviewStat;
import com.doureview.modules.review.mapper.ReviewCommentMapper;
import com.doureview.modules.review.mapper.ReviewContentMapper;
import com.doureview.modules.review.mapper.ReviewMapper;
import com.doureview.modules.review.mapper.ReviewStatMapper;
import com.doureview.modules.review.service.ReviewService;
import com.doureview.modules.review.vo.CommentVO;
import com.doureview.modules.review.vo.ReviewDetailVO;
import com.doureview.modules.review.vo.ReviewListItemVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int NOT_DELETED = 0;
    private static final int REVIEW_PENDING = 0;
    private static final int REVIEW_APPROVED = 1;
    private static final int REVIEW_REJECTED = 2;
    private static final int COMMENT_VISIBLE = 1;

    private final ReviewMapper reviewMapper;
    private final ReviewContentMapper reviewContentMapper;
    private final ReviewStatMapper reviewStatMapper;
    private final ReviewCommentMapper reviewCommentMapper;
    private final MovieMapper movieMapper;
    private final SysUserMapper sysUserMapper;
    private final SensitiveWordMapper sensitiveWordMapper;
    private final NotificationService notificationService;
    private final CacheService cacheService;
    private final DomainEventPublisher domainEventPublisher;

    public ReviewServiceImpl(ReviewMapper reviewMapper,
                             ReviewContentMapper reviewContentMapper,
                             ReviewStatMapper reviewStatMapper,
                             ReviewCommentMapper reviewCommentMapper,
                             MovieMapper movieMapper,
                             SysUserMapper sysUserMapper,
                             SensitiveWordMapper sensitiveWordMapper,
                             NotificationService notificationService,
                             CacheService cacheService,
                             DomainEventPublisher domainEventPublisher) {
        this.reviewMapper = reviewMapper;
        this.reviewContentMapper = reviewContentMapper;
        this.reviewStatMapper = reviewStatMapper;
        this.reviewCommentMapper = reviewCommentMapper;
        this.movieMapper = movieMapper;
        this.sysUserMapper = sysUserMapper;
        this.sensitiveWordMapper = sensitiveWordMapper;
        this.notificationService = notificationService;
        this.cacheService = cacheService;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReview(CreateReviewDTO dto) {
        Long userId = SecurityUtil.currentUserId();
        Movie movie = movieMapper.selectOne(new LambdaQueryWrapper<Movie>()
                .eq(Movie::getId, dto.getMovieId())
                .eq(Movie::getStatus, 1)
                .eq(Movie::getIsDeleted, NOT_DELETED));
        if (movie == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Movie not found");
        }
        validateSensitiveWords(dto.getContent());

        Review review = new Review();
        review.setUserId(userId);
        review.setMovieId(dto.getMovieId());
        review.setRating(dto.getRating());
        review.setSpoilerFlag(Boolean.TRUE.equals(dto.getSpoiler()) ? 1 : 0);
        review.setStatus(REVIEW_PENDING);
        review.setIsDeleted(NOT_DELETED);
        reviewMapper.insert(review);

        ReviewContent content = new ReviewContent();
        content.setReviewId(review.getId());
        content.setContent(dto.getContent().trim());
        content.setVersionNo(1);
        reviewContentMapper.insert(content);

        ReviewStat stat = new ReviewStat();
        stat.setReviewId(review.getId());
        stat.setLikeCount(0L);
        stat.setFavoriteCount(0L);
        stat.setCommentCount(0L);
        reviewStatMapper.insert(stat);
        cacheService.delete(CacheKeys.dashboardMetrics(), CacheKeys.recommendations(userId));
        DomainEvent event = DomainEvent.of(DomainEventTypes.REVIEW_CREATED);
        event.setReviewId(review.getId());
        event.setMovieId(review.getMovieId());
        event.setActorId(userId);
        domainEventPublisher.publishAfterCommit(event);
        return review.getId();
    }

    @Override
    public ReviewDetailVO getReviewDetail(Long reviewId) {
        return cacheService.getOrLoad(CacheKeys.reviewDetail(reviewId), ReviewDetailVO.class, Duration.ofMinutes(5), () -> {
            Review review = requireReview(reviewId);
            return toDetailVO(review);
        });
    }

    @Override
    public PageVO<ReviewListItemVO> queryMovieReviews(Long movieId, ReviewQueryDTO dto) {
        Movie movie = movieMapper.selectOne(new LambdaQueryWrapper<Movie>()
                .eq(Movie::getId, movieId)
                .eq(Movie::getStatus, 1)
                .eq(Movie::getIsDeleted, NOT_DELETED));
        if (movie == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Movie not found");
        }
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getMovieId, movieId)
                .eq(Review::getStatus, REVIEW_APPROVED)
                .eq(Review::getIsDeleted, NOT_DELETED)
                .orderByDesc(Review::getCreatedAt)
                .orderByDesc(Review::getId);
        applyContentKeywordFilter(wrapper, dto.getKeyword());
        Page<Review> page = reviewMapper.selectPage(new Page<>(safePageNo(dto.getPageNo()), safePageSize(dto.getPageSize())), wrapper);
        return new PageVO<>(page.getTotal(), toListItems(page.getRecords()));
    }

    @Override
    public PageVO<ReviewListItemVO> queryAdminReviews(ReviewQueryDTO dto) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getIsDeleted, NOT_DELETED)
                .orderByDesc(Review::getCreatedAt)
                .orderByDesc(Review::getId);
        if (dto.getStatus() != null) {
            wrapper.eq(Review::getStatus, dto.getStatus());
        }
        applyContentKeywordFilter(wrapper, dto.getKeyword());
        Page<Review> page = reviewMapper.selectPage(new Page<>(safePageNo(dto.getPageNo()), safePageSize(dto.getPageSize())), wrapper);
        return new PageVO<>(page.getTotal(), toListItems(page.getRecords()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(CreateCommentDTO dto) {
        Review review = requireReview(dto.getReviewId());
        if (review.getStatus() != REVIEW_APPROVED) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Only approved reviews can be commented");
        }
        ReviewComment comment = new ReviewComment();
        comment.setReviewId(dto.getReviewId());
        comment.setUserId(SecurityUtil.currentUserId());
        comment.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        comment.setContent(dto.getContent().trim());
        comment.setStatus(COMMENT_VISIBLE);
        comment.setIsDeleted(NOT_DELETED);
        reviewCommentMapper.insert(comment);
        reviewStatMapper.update(null, new LambdaUpdateWrapper<ReviewStat>()
                .eq(ReviewStat::getReviewId, dto.getReviewId())
                .setSql("comment_count = comment_count + 1"));
        cacheService.delete(CacheKeys.reviewDetail(dto.getReviewId()), CacheKeys.recommendations(comment.getUserId()));
        DomainEvent event = DomainEvent.of(DomainEventTypes.COMMENT_CREATED);
        event.setReviewId(dto.getReviewId());
        event.setMovieId(review.getMovieId());
        event.setActorId(comment.getUserId());
        event.setAction("COMMENT");
        domainEventPublisher.publishAfterCommit(event);
        return comment.getId();
    }

    @Override
    public List<CommentVO> queryComments(Long reviewId) {
        requireReview(reviewId);
        List<ReviewComment> comments = reviewCommentMapper.selectList(new LambdaQueryWrapper<ReviewComment>()
                .eq(ReviewComment::getReviewId, reviewId)
                .eq(ReviewComment::getStatus, COMMENT_VISIBLE)
                .eq(ReviewComment::getIsDeleted, NOT_DELETED)
                .orderByAsc(ReviewComment::getCreatedAt)
                .orderByAsc(ReviewComment::getId));
        if (comments.isEmpty()) {
            return List.of();
        }
        Map<Long, SysUser> userMap = queryUserMap(comments.stream().map(ReviewComment::getUserId).collect(Collectors.toSet()));
        return comments.stream()
                .map(comment -> {
                    SysUser user = userMap.get(comment.getUserId());
                    return new CommentVO(
                            comment.getId(),
                            comment.getReviewId(),
                            comment.getUserId(),
                            user == null ? null : user.getNickname(),
                            comment.getParentId(),
                            comment.getContent(),
                            comment.getCreatedAt()
                    );
                })
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void moderateReview(Long reviewId, ModerateReviewDTO dto) {
        Review review = requireReview(reviewId);
        String action = dto.getAction().trim().toUpperCase();
        if ("APPROVE".equals(action)) {
            review.setStatus(REVIEW_APPROVED);
        } else if ("REJECT".equals(action)) {
            review.setStatus(REVIEW_REJECTED);
        } else {
            throw new BizException(ErrorCode.BAD_REQUEST, "Action must be APPROVE or REJECT");
        }
        reviewMapper.updateById(review);
        refreshMovieScore(review.getMovieId());
        cacheService.delete(CacheKeys.reviewDetail(reviewId), CacheKeys.movieDetail(review.getMovieId(), true), CacheKeys.movieDetail(review.getMovieId(), false), CacheKeys.dashboardMetrics());
        DomainEvent event = DomainEvent.of(DomainEventTypes.REVIEW_MODERATED);
        event.setReviewId(review.getId());
        event.setMovieId(review.getMovieId());
        event.setUserId(review.getUserId());
        event.setAction(action);
        domainEventPublisher.publishAfterCommit(event);
        notificationService.createNotification(
                review.getUserId(),
                "moderation",
                "影评审核通知",
                "APPROVE".equals(action) ? "你的影评已通过审核" : "你的影评未通过审核",
                "REVIEW",
                review.getId()
        );
    }

    private Review requireReview(Long reviewId) {
        Review review = reviewMapper.selectOne(new LambdaQueryWrapper<Review>()
                .eq(Review::getId, reviewId)
                .eq(Review::getIsDeleted, NOT_DELETED));
        if (review == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "Review not found");
        }
        return review;
    }

    private ReviewDetailVO toDetailVO(Review review) {
        ReviewListItemVO item = toListItems(List.of(review)).get(0);
        return new ReviewDetailVO(
                item.reviewId(),
                item.movieId(),
                item.movieTitle(),
                item.userId(),
                item.nickname(),
                item.rating(),
                item.spoiler(),
                item.status(),
                item.content(),
                item.likeCount(),
                item.favoriteCount(),
                item.commentCount(),
                item.createdAt()
        );
    }

    private List<ReviewListItemVO> toListItems(List<Review> reviews) {
        if (reviews.isEmpty()) {
            return List.of();
        }
        Set<Long> reviewIds = reviews.stream().map(Review::getId).collect(Collectors.toSet());
        Map<Long, ReviewContent> contentMap = queryContentMap(reviewIds);
        Map<Long, ReviewStat> statMap = queryStatMap(reviewIds);
        Map<Long, Movie> movieMap = queryMovieMap(reviews.stream().map(Review::getMovieId).collect(Collectors.toSet()));
        Map<Long, SysUser> userMap = queryUserMap(reviews.stream().map(Review::getUserId).collect(Collectors.toSet()));

        return reviews.stream()
                .map(review -> {
                    ReviewContent content = contentMap.get(review.getId());
                    ReviewStat stat = statMap.get(review.getId());
                    Movie movie = movieMap.get(review.getMovieId());
                    SysUser user = userMap.get(review.getUserId());
                    return new ReviewListItemVO(
                            review.getId(),
                            review.getMovieId(),
                            movie == null ? null : movie.getTitle(),
                            review.getUserId(),
                            user == null ? null : user.getNickname(),
                            review.getRating(),
                            review.getSpoilerFlag() != null && review.getSpoilerFlag() == 1,
                            review.getStatus(),
                            content == null ? "" : content.getContent(),
                            stat == null ? 0L : stat.getLikeCount(),
                            stat == null ? 0L : stat.getFavoriteCount(),
                            stat == null ? 0L : stat.getCommentCount(),
                            review.getCreatedAt()
                    );
                })
                .toList();
    }

    private Map<Long, ReviewContent> queryContentMap(Collection<Long> reviewIds) {
        if (reviewIds.isEmpty()) {
            return Map.of();
        }
        return reviewContentMapper.selectList(new LambdaQueryWrapper<ReviewContent>().in(ReviewContent::getReviewId, reviewIds))
                .stream()
                .collect(Collectors.toMap(ReviewContent::getReviewId, Function.identity(), (a, b) -> a.getVersionNo() >= b.getVersionNo() ? a : b));
    }

    private Map<Long, ReviewStat> queryStatMap(Collection<Long> reviewIds) {
        if (reviewIds.isEmpty()) {
            return Map.of();
        }
        return reviewStatMapper.selectList(new LambdaQueryWrapper<ReviewStat>().in(ReviewStat::getReviewId, reviewIds))
                .stream()
                .collect(Collectors.toMap(ReviewStat::getReviewId, Function.identity(), (a, b) -> a));
    }

    private Map<Long, Movie> queryMovieMap(Collection<Long> movieIds) {
        if (movieIds.isEmpty()) {
            return Map.of();
        }
        return movieMapper.selectBatchIds(movieIds).stream().collect(Collectors.toMap(Movie::getId, Function.identity()));
    }

    private Map<Long, SysUser> queryUserMap(Collection<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return sysUserMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private void applyContentKeywordFilter(LambdaQueryWrapper<Review> wrapper, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return;
        }
        Set<Long> reviewIds = reviewContentMapper.selectList(new LambdaQueryWrapper<ReviewContent>()
                        .like(ReviewContent::getContent, keyword.trim()))
                .stream()
                .map(ReviewContent::getReviewId)
                .collect(Collectors.toSet());
        if (reviewIds.isEmpty()) {
            wrapper.eq(Review::getId, -1L);
            return;
        }
        wrapper.in(Review::getId, reviewIds);
    }

    private void refreshMovieScore(Long movieId) {
        List<Review> approvedReviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getMovieId, movieId)
                .eq(Review::getStatus, REVIEW_APPROVED)
                .eq(Review::getIsDeleted, NOT_DELETED));
        double score = approvedReviews.isEmpty()
                ? 0.0
                : approvedReviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        Movie movie = movieMapper.selectById(movieId);
        if (movie != null) {
            movie.setScore(Math.round(score * 10.0) / 10.0);
            movieMapper.updateById(movie);
        }
    }

    private void validateSensitiveWords(String content) {
        List<SensitiveWord> words = sensitiveWordMapper.selectList(new LambdaQueryWrapper<SensitiveWord>());
        for (SensitiveWord word : words) {
            if (StringUtils.hasText(word.getWord()) && content.contains(word.getWord())) {
                throw new BizException(ErrorCode.BAD_REQUEST, "Review contains sensitive word: " + word.getWord());
            }
        }
    }

    private long safePageNo(Integer pageNo) {
        return pageNo == null || pageNo < 1 ? 1 : pageNo;
    }

    private long safePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }
}
