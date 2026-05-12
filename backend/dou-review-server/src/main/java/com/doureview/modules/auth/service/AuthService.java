package com.doureview.modules.auth.service;

import com.doureview.modules.auth.dto.LoginDTO;
import com.doureview.modules.auth.dto.RefreshTokenDTO;
import com.doureview.modules.auth.dto.RegisterDTO;
import com.doureview.modules.auth.vo.AuthTokenVO;
import com.doureview.modules.auth.vo.UserInfoVO;

public interface AuthService {

    AuthTokenVO login(LoginDTO dto);

    AuthTokenVO register(RegisterDTO dto);

    AuthTokenVO refresh(RefreshTokenDTO dto);

    void logout(RefreshTokenDTO dto);

    UserInfoVO currentUser();
}
