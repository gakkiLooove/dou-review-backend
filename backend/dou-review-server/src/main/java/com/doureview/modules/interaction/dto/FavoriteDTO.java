package com.doureview.modules.interaction.dto;

import jakarta.validation.constraints.NotNull;

public class FavoriteDTO {

    @NotNull
    private Long reviewId;

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }
}
