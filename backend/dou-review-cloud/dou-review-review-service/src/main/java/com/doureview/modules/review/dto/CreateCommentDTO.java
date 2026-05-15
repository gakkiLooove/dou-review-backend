package com.doureview.modules.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCommentDTO {

    @NotNull
    private Long reviewId;

    private Long parentId = 0L;

    @NotBlank
    private String content;
}
