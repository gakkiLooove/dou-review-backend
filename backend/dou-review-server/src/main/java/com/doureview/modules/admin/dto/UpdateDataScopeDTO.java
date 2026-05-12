package com.doureview.modules.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateDataScopeDTO {

    @NotBlank
    @Pattern(regexp = "^(ALL|DEPT|SELF|CUSTOM)$", message = "scopeType must be ALL/DEPT/SELF/CUSTOM")
    private String scopeType;

    private String scopeValue;

    public String getScopeType() {
        return scopeType;
    }

    public void setScopeType(String scopeType) {
        this.scopeType = scopeType;
    }

    public String getScopeValue() {
        return scopeValue;
    }

    public void setScopeValue(String scopeValue) {
        this.scopeValue = scopeValue;
    }
}
