package com.doureview.modules.admin.dto;

import lombok.Data;

@Data
public class OperationLogQueryDTO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private Long userId;
    private String operationType;
}
