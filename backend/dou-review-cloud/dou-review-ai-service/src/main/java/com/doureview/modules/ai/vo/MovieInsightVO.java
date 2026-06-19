package com.doureview.modules.ai.vo;

import java.util.List;

public record MovieInsightVO(
        boolean aiAvailable,
        String provider,
        String model,
        String summary,
        List<String> themes,
        List<String> reviewAngles,
        List<String> watchTips,
        String spoilerWarning
) {
}
