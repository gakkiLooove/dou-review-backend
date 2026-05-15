package com.doureview.modules.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.common.exception.BizException;
import com.doureview.common.util.HashUtil;
import com.doureview.common.util.SecurityUtil;
import com.doureview.modules.auth.dto.LoginDTO;
import com.doureview.modules.auth.dto.RefreshTokenDTO;
import com.doureview.modules.auth.dto.RegisterDTO;
import com.doureview.modules.auth.dto.SendSmsCodeDTO;
import com.doureview.modules.auth.dto.SmsLoginDTO;
import com.doureview.modules.auth.dto.UpdateProfileDTO;
import com.doureview.modules.auth.entity.AuthRefreshToken;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.AuthRefreshTokenMapper;
import com.doureview.modules.auth.mapper.SysUserMapper;
import com.doureview.modules.auth.service.AuthService;
import com.doureview.modules.auth.service.SmsCodeService;
import com.doureview.modules.auth.sms.SmsCodeScene;
import com.doureview.modules.auth.vo.AuthTokenVO;
import com.doureview.modules.auth.vo.UserInfoVO;
import com.doureview.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class AuthServiceImpl implements AuthService {

    private static final int USER_STATUS_ACTIVE = 1;
    private static final int REFRESH_STATUS_ACTIVE = 1;
    private static final int REFRESH_STATUS_REVOKED = 0;

    private final SysUserMapper sysUserMapper;
    private final AuthRefreshTokenMapper authRefreshTokenMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final SmsCodeService smsCodeService;
    private final CacheService cacheService;

    public AuthServiceImpl(SysUserMapper sysUserMapper,
                           AuthRefreshTokenMapper authRefreshTokenMapper,
                           JwtTokenProvider jwtTokenProvider,
                           PasswordEncoder passwordEncoder,
                           SmsCodeService smsCodeService,
                           CacheService cacheService) {
        this.sysUserMapper = sysUserMapper;
        this.authRefreshTokenMapper = authRefreshTokenMapper;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.smsCodeService = smsCodeService;
        this.cacheService = cacheService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthTokenVO login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMobile, dto.getMobile()));
        if (user == null || !Objects.equals(user.getStatus(), USER_STATUS_ACTIVE)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "Mobile or password is incorrect");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "Mobile or password is incorrect");
        }
        return buildAndPersistTokenResponse(user);
    }

    @Override
    public void sendSmsCode(SendSmsCodeDTO dto) {
        smsCodeService.sendCode(dto.getMobile(), SmsCodeScene.valueOf(dto.getScene()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthTokenVO smsLogin(SmsLoginDTO dto) {
        smsCodeService.consumeCode(dto.getMobile(), SmsCodeScene.LOGIN, dto.getCode());
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMobile, dto.getMobile()));
        if (user == null) {
            user = createUser(dto.getMobile(), dto.getNickname(), dto.getPassword());
        }
        if (!Objects.equals(user.getStatus(), USER_STATUS_ACTIVE)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "User is unavailable");
        }
        return buildAndPersistTokenResponse(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthTokenVO register(RegisterDTO dto) {
        smsCodeService.consumeCode(dto.getMobile(), SmsCodeScene.REGISTER, dto.getCode());
        validatePasswordIfPresent(dto.getPassword());
        Long duplicated = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMobile, dto.getMobile()));
        if (duplicated != null && duplicated > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Mobile is already registered");
        }

        SysUser user = createUser(dto.getMobile(), dto.getNickname(), dto.getPassword());

        return buildAndPersistTokenResponse(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthTokenVO refresh(RefreshTokenDTO dto) {
        Claims claims = parseRefreshClaims(dto.getRefreshToken());
        Long userId = Long.parseLong(claims.getSubject());

        String digest = HashUtil.sha256Hex(dto.getRefreshToken());
        AuthRefreshToken record = authRefreshTokenMapper.selectOne(new LambdaQueryWrapper<AuthRefreshToken>()
                .eq(AuthRefreshToken::getTokenDigest, digest)
                .eq(AuthRefreshToken::getStatus, REFRESH_STATUS_ACTIVE)
                .eq(AuthRefreshToken::getUserId, userId));
        if (record == null || record.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "Refresh token is invalid");
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || !Objects.equals(user.getStatus(), USER_STATUS_ACTIVE)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "User is unavailable");
        }

        revokeRefreshTokenByDigest(digest);
        return buildAndPersistTokenResponse(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(RefreshTokenDTO dto) {
        try {
            parseRefreshClaims(dto.getRefreshToken());
            String digest = HashUtil.sha256Hex(dto.getRefreshToken());
            revokeRefreshTokenByDigest(digest);
        } catch (BizException ignored) {
            // Idempotent logout: keep success for already invalid/expired refresh token.
        }
    }

    @Override
    public UserInfoVO currentUser() {
        Long userId = SecurityUtil.currentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || !Objects.equals(user.getStatus(), USER_STATUS_ACTIVE)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "User is unavailable");
        }
        return toUserInfo(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoVO updateProfile(UpdateProfileDTO dto) {
        Long userId = SecurityUtil.currentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || !Objects.equals(user.getStatus(), USER_STATUS_ACTIVE)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "User is unavailable");
        }
        user.setNickname(dto.getNickname().trim());
        sysUserMapper.updateById(user);
        return toUserInfo(user);
    }

    private AuthTokenVO buildAndPersistTokenResponse(SysUser user) {
        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getRoleCode());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId(), user.getRoleCode());

        AuthRefreshToken record = new AuthRefreshToken();
        record.setUserId(user.getId());
        record.setTokenDigest(HashUtil.sha256Hex(refreshToken));
        record.setStatus(REFRESH_STATUS_ACTIVE);
        record.setDeviceInfo("web");
        record.setExpiresAt(LocalDateTime.now().plusSeconds(jwtTokenProvider.getRefreshExpireSeconds()));
        authRefreshTokenMapper.insert(record);

        UserInfoVO userInfo = toUserInfo(user);

        AuthTokenVO vo = new AuthTokenVO();
        vo.setAccessToken(accessToken);
        vo.setRefreshToken(refreshToken);
        vo.setExpiresIn(jwtTokenProvider.getAccessExpireSeconds());
        vo.setUserId(user.getId());
        vo.setRoleCode(user.getRoleCode());
        vo.setUserInfo(userInfo);
        return vo;
    }

    private UserInfoVO toUserInfo(SysUser user) {
        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setUserId(user.getId());
        userInfo.setMobile(user.getMobile());
        userInfo.setNickname(user.getNickname());
        userInfo.setRoleCode(user.getRoleCode());
        return userInfo;
    }

    private Claims parseRefreshClaims(String refreshToken) {
        try {
            Claims claims = jwtTokenProvider.parseClaims(refreshToken);
            String tokenType = claims.get("tokenType", String.class);
            if (!"refresh".equals(tokenType)) {
                throw new BizException(ErrorCode.UNAUTHORIZED, "Refresh token is invalid");
            }
            return claims;
        } catch (Exception ex) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "Refresh token is invalid");
        }
    }

    private void revokeRefreshTokenByDigest(String digest) {
        authRefreshTokenMapper.update(null, new LambdaUpdateWrapper<AuthRefreshToken>()
                .eq(AuthRefreshToken::getTokenDigest, digest)
                .set(AuthRefreshToken::getStatus, REFRESH_STATUS_REVOKED));
    }

    private SysUser createUser(String mobile, String nickname, String password) {
        validatePasswordIfPresent(password);
        SysUser user = new SysUser();
        user.setMobile(mobile);
        user.setNickname(nickname == null || nickname.isBlank() ? defaultNickname(mobile) : nickname.trim());
        user.setPasswordHash(passwordEncoder.encode(password == null || password.isBlank() ? randomUnusablePassword() : password));
        user.setRoleCode("USER");
        user.setStatus(USER_STATUS_ACTIVE);
        sysUserMapper.insert(user);
        cacheService.delete(CacheKeys.dashboardMetrics());
        return user;
    }

    private void validatePasswordIfPresent(String password) {
        if (password == null || password.isBlank()) {
            return;
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Password must contain letters and digits");
        }
    }

    private String randomUnusablePassword() {
        return java.util.UUID.randomUUID() + "-sms-only";
    }

    private String defaultNickname(String mobile) {
        return "user_" + mobile.substring(mobile.length() - 4);
    }
}
