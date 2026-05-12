package com.doureview.modules.review.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.review.dto.CreateReviewDTO;
import com.doureview.modules.review.service.ReviewService;
import com.doureview.modules.review.vo.ReviewDetailVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/reviews")
public class UserReviewController {

    private final ReviewService reviewService;

    public UserReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public Result<Map<String, Long>> createReview(@Valid @RequestBody CreateReviewDTO dto) {
        Long reviewId = reviewService.createReview(dto);
        return Result.success(Map.of("reviewId", reviewId));
    }

    @GetMapping("/{reviewId}")
    public Result<ReviewDetailVO> getReviewDetail(@PathVariable Long reviewId) {
        return Result.success(reviewService.getReviewDetail(reviewId));
    }
}
