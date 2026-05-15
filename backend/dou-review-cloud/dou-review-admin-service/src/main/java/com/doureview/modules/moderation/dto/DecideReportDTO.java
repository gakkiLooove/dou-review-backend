package com.doureview.modules.moderation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DecideReportDTO {

    @NotBlank
    private String decision;

    private String reason;
}
