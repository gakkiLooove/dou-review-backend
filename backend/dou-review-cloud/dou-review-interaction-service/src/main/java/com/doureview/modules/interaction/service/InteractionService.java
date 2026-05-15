package com.doureview.modules.interaction.service;

public interface InteractionService {

    boolean likeReview(Long reviewId);

    boolean unlikeReview(Long reviewId);

    boolean favoriteReview(Long reviewId);

    boolean unfavoriteReview(Long reviewId);

    boolean followUser(Long followingId);

    boolean unfollowUser(Long followingId);
}
