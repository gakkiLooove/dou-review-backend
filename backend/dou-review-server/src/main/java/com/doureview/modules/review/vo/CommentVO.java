package com.doureview.modules.review.vo;

import java.time.LocalDateTime;

public record CommentVO(
        Long commentId,
        Long reviewId,
        Long userId,
        String nickname,
        Long parentId,
        String content,
        LocalDateTime createdAt
) {
}
