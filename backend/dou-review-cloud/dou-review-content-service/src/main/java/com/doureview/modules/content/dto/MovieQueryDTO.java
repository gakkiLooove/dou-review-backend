package com.doureview.modules.content.dto;

import lombok.Data;

@Data
public class MovieQueryDTO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String categoryName;
    private String tagName;
    private Integer status;
    private String sortBy = "sourceRank";
}
