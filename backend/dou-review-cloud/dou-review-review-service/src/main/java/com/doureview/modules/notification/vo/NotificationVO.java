package com.doureview.modules.notification.vo;

import java.time.LocalDateTime;

public record NotificationVO(
        Long id,
        String type,
        String title,
        String content,
        String bizType,
        Long bizId,
        Boolean read,
        LocalDateTime createdAt
) {
}
