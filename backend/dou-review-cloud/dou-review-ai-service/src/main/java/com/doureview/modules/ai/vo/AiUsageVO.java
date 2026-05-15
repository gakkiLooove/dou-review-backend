package com.doureview.modules.ai.vo;

import java.util.List;

public record AiUsageVO(
        long todayCalls,
        long failedCalls,
        long averageLatencyMs,
        List<AiUsageSceneVO> scenes
) {
}
