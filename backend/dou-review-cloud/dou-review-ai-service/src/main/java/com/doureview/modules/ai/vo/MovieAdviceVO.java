package com.doureview.modules.ai.vo;

import java.util.List;

public record MovieAdviceVO(
        boolean aiAvailable,
        String provider,
        String model,
        String summary,
        List<MovieAdviceItemVO> recommendations,
        List<String> viewingTips
) {
}
