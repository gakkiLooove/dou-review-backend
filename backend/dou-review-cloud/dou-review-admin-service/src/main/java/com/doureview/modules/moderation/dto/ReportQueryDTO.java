package com.doureview.modules.moderation.dto;

import lombok.Data;

@Data
public class ReportQueryDTO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private Integer status;
    private String targetType;
}
