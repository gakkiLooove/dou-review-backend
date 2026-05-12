package com.doureview.modules.moderation.vo;

import java.time.LocalDateTime;

public record ReportVO(
        Long reportId,
        String targetType,
        Long targetId,
        Long reporterId,
        String reporterNickname,
        String reason,
        String evidence,
        Integer status,
        LocalDateTime createdAt
) {
}
