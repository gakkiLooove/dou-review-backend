package com.doureview.modules.moderation.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.moderation.dto.ModerateReviewDTO;
import com.doureview.modules.review.dto.ReviewQueryDTO;
import com.doureview.modules.review.service.ReviewService;
import com.doureview.modules.review.vo.ReviewListItemVO;
import com.doureview.common.api.PageVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/reviews")
public class ModerationController {

    private final ReviewService reviewService;

    public ModerationController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public Result<PageVO<ReviewListItemVO>> queryReviews(@ModelAttribute ReviewQueryDTO dto) {
        return Result.success(reviewService.queryAdminReviews(dto));
    }

    @PutMapping("/{reviewId}/moderate")
    public Result<Void> moderate(@PathVariable("reviewId") Long reviewId, @Valid @RequestBody ModerateReviewDTO dto) {
        reviewService.moderateReview(reviewId, dto);
        return Result.success(null);
    }
}
