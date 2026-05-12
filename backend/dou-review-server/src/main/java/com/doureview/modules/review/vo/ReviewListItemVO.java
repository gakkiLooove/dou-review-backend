package com.doureview.modules.review.vo;

import java.time.LocalDateTime;

public record ReviewListItemVO(
        Long reviewId,
        Long movieId,
        String movieTitle,
        Long userId,
        String nickname,
        Integer rating,
        Boolean spoiler,
        Integer status,
        String content,
        Long likeCount,
        Long favoriteCount,
        Long commentCount,
        LocalDateTime createdAt
) {
}
