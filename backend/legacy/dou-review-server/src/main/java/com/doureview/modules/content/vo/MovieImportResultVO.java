package com.doureview.modules.content.vo;

import java.util.List;

public record MovieImportResultVO(
        int added,
        int updated,
        int skipped,
        List<MovieImportFailureVO> failures
) {
}
