package com.doureview.modules.ai.vo;

import java.util.List;

public record ModerationSummaryVO(
        boolean aiAvailable,
        String provider,
        String model,
        String summary,
        String riskLevel,
        List<String> riskReasons,
        String suggestedAction,
        String adminNote
) {
}
