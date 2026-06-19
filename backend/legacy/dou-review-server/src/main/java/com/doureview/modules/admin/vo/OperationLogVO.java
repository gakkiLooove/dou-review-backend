package com.doureview.modules.admin.vo;

import java.time.LocalDateTime;

public record OperationLogVO(
        Long id,
        Long userId,
        String operationType,
        String requestUri,
        String requestMethod,
        Integer responseCode,
        String traceId,
        LocalDateTime createdAt
) {
}
