package com.doureview.modules.content.vo;

public record MovieImportFailureVO(
        Long sourceId,
        String title,
        String reason
) {
}
