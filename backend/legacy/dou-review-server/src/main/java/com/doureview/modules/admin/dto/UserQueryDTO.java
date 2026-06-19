package com.doureview.modules.admin.dto;

import lombok.Data;

@Data
public class UserQueryDTO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String roleCode;
    private Integer status;
}
