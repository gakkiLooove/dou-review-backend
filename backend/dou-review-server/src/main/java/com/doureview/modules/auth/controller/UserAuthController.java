package com.doureview.modules.auth.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.auth.dto.LoginDTO;
import com.doureview.modules.auth.dto.RefreshTokenDTO;
import com.doureview.modules.auth.dto.RegisterDTO;
import com.doureview.modules.auth.dto.SendSmsCodeDTO;
import com.doureview.modules.auth.dto.SmsLoginDTO;
import com.doureview.modules.auth.dto.UpdateProfileDTO;
import com.doureview.modules.auth.service.AuthService;
import com.doureview.modules.auth.vo.AuthTokenVO;
import com.doureview.modules.auth.vo.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user/auth")
public class UserAuthController {

    private final AuthService authService;

    public UserAuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<AuthTokenVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @PostMapping("/sms-code")
    public Result<Void> sendSmsCode(@Valid @RequestBody SendSmsCodeDTO dto) {
        authService.sendSmsCode(dto);
        return Result.success(null);
    }

    @PostMapping("/sms-login")
    public Result<AuthTokenVO> smsLogin(@Valid @RequestBody SmsLoginDTO dto) {
        return Result.success(authService.smsLogin(dto));
    }

    @PostMapping("/register")
    public Result<AuthTokenVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(authService.register(dto));
    }

    @PostMapping("/refresh")
    public Result<AuthTokenVO> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        return Result.success(authService.refresh(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@Valid @RequestBody RefreshTokenDTO dto) {
        authService.logout(dto);
        return Result.success(null);
    }

    @GetMapping("/me")
    public Result<UserInfoVO> currentUser() {
        return Result.success(authService.currentUser());
    }

    @PutMapping("/profile")
    public Result<UserInfoVO> updateProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        return Result.success(authService.updateProfile(dto));
    }
}
