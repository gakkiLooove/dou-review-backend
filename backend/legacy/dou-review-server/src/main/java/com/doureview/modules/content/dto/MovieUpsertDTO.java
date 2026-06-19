package com.doureview.modules.content.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class MovieUpsertDTO {

    @NotBlank
    private String title;

    private String summary;
    private LocalDate releaseDate;

    @Min(1)
    private Integer durationMinutes;

    @Min(0)
    @Max(10)
    private Double score = 0.0;

    private Integer status = 1;
    private String originalTitle;
    private String originalLanguage;
    private String posterPath;
    private String backdropPath;
    private String sourceProvider;
    private String sourceId;
    private String sourceUrl;
    private Integer sourceRank;
    private Long voteCount;
    private Double popularity;
    private List<String> categories = List.of();
    private List<String> tags = List.of();
    private List<String> directors = List.of();
    private List<String> actors = List.of();
}
