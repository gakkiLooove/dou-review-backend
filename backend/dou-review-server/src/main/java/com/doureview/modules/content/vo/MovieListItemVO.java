package com.doureview.modules.content.vo;

import java.time.LocalDate;
import java.util.List;

public record MovieListItemVO(
        Long id,
        String title,
        String summary,
        LocalDate releaseDate,
        Integer durationMinutes,
        Double score,
        Integer status,
        List<String> categories,
        List<String> tags
) {
}
