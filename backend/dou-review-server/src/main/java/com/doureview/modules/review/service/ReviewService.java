package com.doureview.modules.review.service;

import com.doureview.modules.review.dto.CreateReviewDTO;
import com.doureview.modules.review.vo.ReviewDetailVO;

public interface ReviewService {

    Long createReview(CreateReviewDTO dto);

    ReviewDetailVO getReviewDetail(Long reviewId);
}
