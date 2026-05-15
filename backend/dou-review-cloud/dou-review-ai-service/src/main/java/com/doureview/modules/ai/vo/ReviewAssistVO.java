package com.doureview.modules.ai.vo;

import java.util.List;

public record ReviewAssistVO(
        boolean aiAvailable,
        String provider,
        String model,
        List<String> titleSuggestions,
        List<String> outline,
        String polishedContent,
        List<String> riskTips
) {
}
