package com.doureview.modules.admin.vo;

public record UserAdminVO(
        Long userId,
        String mobile,
        String nickname,
        String roleCode,
        Integer status
) {
}
