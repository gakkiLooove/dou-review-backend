package com.doureview.modules.content.vo;

import java.time.LocalDate;
import java.util.List;

public record MovieListItemVO(
        Long id,
        String title,
        String originalTitle,
        String originalLanguage,
        String summary,
        LocalDate releaseDate,
        Integer durationMinutes,
        Double score,
        Integer status,
        String posterPath,
        String posterUrl,
        String backdropPath,
        String backdropUrl,
        String sourceProvider,
        String sourceId,
        String sourceUrl,
        Integer sourceRank,
        Long voteCount,
        Double popularity,
        List<String> categories,
        List<String> tags
) {
}
