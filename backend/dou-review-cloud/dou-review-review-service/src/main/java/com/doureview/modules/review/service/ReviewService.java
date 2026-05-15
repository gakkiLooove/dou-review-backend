package com.doureview.modules.review.service;

import com.doureview.common.api.PageVO;
import com.doureview.modules.moderation.dto.ModerateReviewDTO;
import com.doureview.modules.review.dto.CreateCommentDTO;
import com.doureview.modules.review.dto.CreateReviewDTO;
import com.doureview.modules.review.dto.ReviewQueryDTO;
import com.doureview.modules.review.vo.CommentVO;
import com.doureview.modules.review.vo.ReviewDetailVO;
import com.doureview.modules.review.vo.ReviewListItemVO;

import java.util.List;

public interface ReviewService {

    Long createReview(CreateReviewDTO dto);

    ReviewDetailVO getReviewDetail(Long reviewId);

    PageVO<ReviewListItemVO> queryMovieReviews(Long movieId, ReviewQueryDTO dto);

    PageVO<ReviewListItemVO> queryAdminReviews(ReviewQueryDTO dto);

    Long createComment(CreateCommentDTO dto);

    List<CommentVO> queryComments(Long reviewId);

    void moderateReview(Long reviewId, ModerateReviewDTO dto);
}
