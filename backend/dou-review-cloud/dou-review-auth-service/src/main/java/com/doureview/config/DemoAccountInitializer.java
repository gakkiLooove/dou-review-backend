package com.doureview.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.modules.auth.entity.SysUser;
import com.doureview.modules.auth.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(1)
public class DemoAccountInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoAccountInitializer.class);
    private static final String DEMO_PASSWORD = "Demo123456";

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    public DemoAccountInitializer(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<DemoAccount> accounts = List.of(
                    new DemoAccount("13800000000", "dream_user", "USER"),
                    new DemoAccount("13800000001", "content_admin", "ADMIN_CONTENT"),
                    new DemoAccount("13800000002", "super_admin", "ADMIN_SUPER"),
                    new DemoAccount("13800000003", "review_admin", "ADMIN_REVIEW"),
                    new DemoAccount("13800000004", "user_admin", "ADMIN_USER"),
                    new DemoAccount("13800000005", "audit_admin", "ADMIN_AUDIT")
            );
            for (DemoAccount account : accounts) {
                createIfAbsent(account);
            }
        } catch (Exception ex) {
            log.warn("Demo accounts were not initialized. Please ensure database schema is ready: {}", ex.getMessage());
        }
    }

    private void createIfAbsent(DemoAccount account) {
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getMobile, account.mobile()));
        if (count != null && count > 0) {
            SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getMobile, account.mobile()));
            user.setRoleCode(account.roleCode());
            user.setStatus(1);
            user.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
            if (user.getNickname() == null || user.getNickname().isBlank()) {
                user.setNickname(account.nickname());
            }
            sysUserMapper.updateById(user);
            return;
        }
        SysUser user = new SysUser();
        user.setMobile(account.mobile());
        user.setNickname(account.nickname());
        user.setRoleCode(account.roleCode());
        user.setStatus(1);
        user.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
        sysUserMapper.insert(user);
    }

    private record DemoAccount(String mobile, String nickname, String roleCode) {
    }
}
