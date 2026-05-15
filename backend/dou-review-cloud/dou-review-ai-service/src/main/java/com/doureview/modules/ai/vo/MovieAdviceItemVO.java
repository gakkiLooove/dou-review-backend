package com.doureview.modules.ai.vo;

public record MovieAdviceItemVO(
        Long movieId,
        String title,
        String reason,
        String fit,
        String confidence
) {
}
