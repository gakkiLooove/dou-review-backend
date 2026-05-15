package com.doureview.modules.auth.service;

import com.doureview.modules.auth.dto.LoginDTO;
import com.doureview.modules.auth.dto.RefreshTokenDTO;
import com.doureview.modules.auth.dto.RegisterDTO;
import com.doureview.modules.auth.dto.SendSmsCodeDTO;
import com.doureview.modules.auth.dto.SmsLoginDTO;
import com.doureview.modules.auth.dto.UpdateProfileDTO;
import com.doureview.modules.auth.vo.AuthTokenVO;
import com.doureview.modules.auth.vo.UserInfoVO;

public interface AuthService {

    AuthTokenVO login(LoginDTO dto);

    void sendSmsCode(SendSmsCodeDTO dto);

    AuthTokenVO smsLogin(SmsLoginDTO dto);

    AuthTokenVO register(RegisterDTO dto);

    AuthTokenVO refresh(RefreshTokenDTO dto);

    void logout(RefreshTokenDTO dto);

    UserInfoVO currentUser();

    UserInfoVO updateProfile(UpdateProfileDTO dto);
}
