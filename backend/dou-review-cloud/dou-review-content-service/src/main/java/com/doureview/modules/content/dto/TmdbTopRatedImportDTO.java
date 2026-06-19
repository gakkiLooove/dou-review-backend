package com.doureview.modules.content.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TmdbTopRatedImportDTO {

    private Integer limit = 100;

    @Pattern(regexp = "^[a-z]{2}-[A-Z]{2}$")
    private String language = "zh-CN";
}
