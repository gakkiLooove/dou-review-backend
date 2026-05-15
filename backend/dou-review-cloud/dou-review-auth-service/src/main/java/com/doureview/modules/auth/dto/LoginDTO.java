package com.doureview.modules.auth.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;

public class LoginDTO {

    @NotBlank
    @Pattern(regexp = "^1\\d{10}$", message = "mobile format is invalid")
    private String mobile;

    @NotBlank
    private String password;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
