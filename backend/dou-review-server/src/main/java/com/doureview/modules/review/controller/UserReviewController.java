package com.doureview.modules.review.controller;

import com.doureview.common.api.PageVO;
import com.doureview.common.api.Result;
import com.doureview.modules.review.dto.CreateCommentDTO;
import com.doureview.modules.review.dto.CreateReviewDTO;
import com.doureview.modules.review.dto.ReviewQueryDTO;
import com.doureview.modules.review.service.ReviewService;
import com.doureview.modules.review.vo.CommentVO;
import com.doureview.modules.review.vo.ReviewDetailVO;
import com.doureview.modules.review.vo.ReviewListItemVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.List;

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
    public Result<ReviewDetailVO> getReviewDetail(@PathVariable("reviewId") Long reviewId) {
        return Result.success(reviewService.getReviewDetail(reviewId));
    }

    @GetMapping("/movie/{movieId}")
    public Result<PageVO<ReviewListItemVO>> queryMovieReviews(@PathVariable("movieId") Long movieId, @ModelAttribute ReviewQueryDTO dto) {
        return Result.success(reviewService.queryMovieReviews(movieId, dto));
    }

    @PostMapping("/comments")
    public Result<Map<String, Long>> createComment(@Valid @RequestBody CreateCommentDTO dto) {
        return Result.success(Map.of("commentId", reviewService.createComment(dto)));
    }

    @GetMapping("/{reviewId}/comments")
    public Result<List<CommentVO>> queryComments(@PathVariable("reviewId") Long reviewId) {
        return Result.success(reviewService.queryComments(reviewId));
    }
}
