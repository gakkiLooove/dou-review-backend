package com.doureview.modules.admin.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class UpdateRolePermissionsDTO {

    @NotEmpty
    private List<String> permissionCodes;

    public List<String> getPermissionCodes() {
        return permissionCodes;
    }

    public void setPermissionCodes(List<String> permissionCodes) {
        this.permissionCodes = permissionCodes;
    }
}
