package com.doureview.modules.ai.vo;

public record AiUsageSceneVO(
        String scenario,
        long calls,
        long failedCalls,
        long averageLatencyMs
) {
}
