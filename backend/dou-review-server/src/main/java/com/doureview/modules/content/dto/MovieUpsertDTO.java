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
    private List<String> categories = List.of();
    private List<String> tags = List.of();
    private List<String> directors = List.of();
    private List<String> actors = List.of();
}
