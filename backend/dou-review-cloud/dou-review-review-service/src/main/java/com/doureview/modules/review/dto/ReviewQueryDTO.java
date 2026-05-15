package com.doureview.modules.review.dto;

import lombok.Data;

@Data
public class ReviewQueryDTO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private Integer status;
    private String keyword;
}
