package com.doureview.modules.review.service.impl;

import com.doureview.modules.review.dto.CreateReviewDTO;
import com.doureview.modules.review.service.ReviewService;
import com.doureview.modules.review.vo.ReviewDetailVO;
import org.springframework.stereotype.Service;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Override
    public Long createReview(CreateReviewDTO dto) {
        return 1L;
    }

    @Override
    public ReviewDetailVO getReviewDetail(Long reviewId) {
        return new ReviewDetailVO(reviewId, 1L, 9, "Sample review content");
    }
}
