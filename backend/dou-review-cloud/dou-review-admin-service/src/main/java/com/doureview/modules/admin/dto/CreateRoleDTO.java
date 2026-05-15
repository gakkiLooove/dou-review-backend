package com.doureview.modules.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class CreateRoleDTO {

    @NotBlank
    @Pattern(regexp = "^[A-Z_]{3,64}$", message = "roleCode must be uppercase with underscore")
    private String roleCode;

    @NotBlank
    private String roleName;

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }
}
