package com.doureview.modules.interaction.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.interaction.dto.FavoriteDTO;
import com.doureview.modules.interaction.dto.FollowDTO;
import com.doureview.modules.interaction.dto.LikeDTO;
import com.doureview.modules.interaction.service.InteractionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/interactions")
public class InteractionController {

    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/likes")
    public Result<Map<String, Object>> like(@Valid @RequestBody LikeDTO dto) {
        return Result.success(Map.of("liked", interactionService.likeReview(dto.getReviewId()), "reviewId", dto.getReviewId()));
    }

    @DeleteMapping("/likes/{reviewId}")
    public Result<Map<String, Object>> unlike(@PathVariable("reviewId") Long reviewId) {
        return Result.success(Map.of("liked", interactionService.unlikeReview(reviewId), "reviewId", reviewId));
    }

    @PostMapping("/favorites")
    public Result<Map<String, Object>> favorite(@Valid @RequestBody FavoriteDTO dto) {
        return Result.success(Map.of("favorited", interactionService.favoriteReview(dto.getReviewId()), "reviewId", dto.getReviewId()));
    }

    @DeleteMapping("/favorites/{reviewId}")
    public Result<Map<String, Object>> unfavorite(@PathVariable("reviewId") Long reviewId) {
        return Result.success(Map.of("favorited", interactionService.unfavoriteReview(reviewId), "reviewId", reviewId));
    }

    @PostMapping("/follows")
    public Result<Map<String, Object>> follow(@Valid @RequestBody FollowDTO dto) {
        return Result.success(Map.of("followed", interactionService.followUser(dto.getFollowingId()), "followingId", dto.getFollowingId()));
    }

    @DeleteMapping("/follows/{followingId}")
    public Result<Map<String, Object>> unfollow(@PathVariable("followingId") Long followingId) {
        return Result.success(Map.of("followed", interactionService.unfollowUser(followingId), "followingId", followingId));
    }
}
