package com.doureview.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Order(2)
public class DemoDictionaryInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDictionaryInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    public DemoDictionaryInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            repairRoleNames();
            repairPermissionNames();
            repairRolePermissions();
            repairDataScopes();
            repairSensitiveWords();
        } catch (Exception ex) {
            log.warn("Demo dictionary data was not repaired: {}", ex.getMessage());
        }
    }

    private void repairRoleNames() {
        List<RoleName> roles = List.of(
                new RoleName("ADMIN_SUPER", "超级管理员"),
                new RoleName("ADMIN_CONTENT", "内容管理员"),
                new RoleName("ADMIN_REVIEW", "影评管理员"),
                new RoleName("ADMIN_USER", "用户管理员"),
                new RoleName("ADMIN_AUDIT", "审计管理员"),
                new RoleName("USER", "普通用户")
        );
        for (RoleName role : roles) {
            jdbcTemplate.update("update sys_role set role_name = ? where role_code = ?", role.roleName(), role.roleCode());
        }
    }

    private void repairPermissionNames() {
        List<PermissionSeed> permissions = List.of(
                new PermissionSeed("admin:permissions:role:list", "查看角色权限", "API"),
                new PermissionSeed("admin:permissions:role:create", "创建后台角色", "API"),
                new PermissionSeed("admin:permissions:role:update", "维护角色权限", "API"),
                new PermissionSeed("admin:permissions:scope:update", "维护数据范围", "API"),
                new PermissionSeed("admin:dashboard:metrics:view", "查看仪表盘", "API"),
                new PermissionSeed("admin:user:list", "查看用户列表", "API"),
                new PermissionSeed("admin:movie:list", "查看电影列表", "API"),
                new PermissionSeed("admin:movie:write", "维护电影内容", "API"),
                new PermissionSeed("admin:review:moderate", "审核影评内容", "API"),
                new PermissionSeed("admin:report:decision", "处理用户举报", "API"),
                new PermissionSeed("admin:log:list", "查看审计日志", "API")
        );
        for (PermissionSeed permission : permissions) {
            jdbcTemplate.update("""
                    insert into sys_permission (permission_code, permission_name, permission_type)
                    values (?, ?, ?)
                    on duplicate key update permission_name = values(permission_name), permission_type = values(permission_type)
                    """, permission.code(), permission.name(), permission.type());
        }
    }

    private void repairRolePermissions() {
        Map<String, List<String>> rolePermissions = new LinkedHashMap<>();
        rolePermissions.put("ADMIN_SUPER", List.of(
                "admin:permissions:role:list",
                "admin:permissions:role:create",
                "admin:permissions:role:update",
                "admin:permissions:scope:update",
                "admin:dashboard:metrics:view",
                "admin:user:list",
                "admin:movie:list",
                "admin:movie:write",
                "admin:review:moderate",
                "admin:report:decision",
                "admin:log:list"
        ));
        rolePermissions.put("ADMIN_CONTENT", List.of(
                "admin:dashboard:metrics:view",
                "admin:movie:list",
                "admin:movie:write",
                "admin:review:moderate",
                "admin:report:decision"
        ));
        rolePermissions.put("ADMIN_REVIEW", List.of(
                "admin:dashboard:metrics:view",
                "admin:review:moderate",
                "admin:report:decision"
        ));
        rolePermissions.put("ADMIN_USER", List.of(
                "admin:dashboard:metrics:view",
                "admin:user:list"
        ));
        rolePermissions.put("ADMIN_AUDIT", List.of(
                "admin:dashboard:metrics:view",
                "admin:log:list"
        ));
        rolePermissions.put("USER", List.of());

        for (Map.Entry<String, List<String>> entry : rolePermissions.entrySet()) {
            Long roleId = roleId(entry.getKey());
            if (roleId == null) {
                continue;
            }
            jdbcTemplate.update("delete from sys_role_permission where role_id = ?", roleId);
            List<Long> permissionIds = permissionIds(entry.getValue());
            for (Long permissionId : permissionIds) {
                jdbcTemplate.update("""
                        insert into sys_role_permission (role_id, permission_id)
                        values (?, ?)
                        on duplicate key update permission_id = values(permission_id)
                        """, roleId, permissionId);
            }
        }
    }

    private void repairDataScopes() {
        Map<String, String> scopes = Map.of(
                "ADMIN_SUPER", "ALL",
                "ADMIN_CONTENT", "CUSTOM",
                "ADMIN_REVIEW", "CUSTOM",
                "ADMIN_USER", "CUSTOM",
                "ADMIN_AUDIT", "SELF",
                "USER", "SELF"
        );
        Map<String, String> scopeValues = Map.of(
                "ADMIN_CONTENT", "CONTENT",
                "ADMIN_REVIEW", "REVIEW",
                "ADMIN_USER", "USER",
                "ADMIN_AUDIT", "AUDIT"
        );
        for (Map.Entry<String, String> entry : scopes.entrySet()) {
            Long roleId = roleId(entry.getKey());
            if (roleId == null) {
                continue;
            }
            jdbcTemplate.update("delete from sys_data_scope where role_id = ?", roleId);
            jdbcTemplate.update("""
                    insert into sys_data_scope (role_id, scope_type, scope_value)
                    values (?, ?, ?)
                    """, roleId, entry.getValue(), scopeValues.get(entry.getKey()));
        }
    }

    private Long roleId(String roleCode) {
        List<Long> ids = jdbcTemplate.query(
                "select id from sys_role where role_code = ? limit 1",
                (rs, rowNum) -> rs.getLong("id"),
                roleCode
        );
        return ids.isEmpty() ? null : ids.get(0);
    }

    private List<Long> permissionIds(List<String> codes) {
        List<Long> ids = new ArrayList<>();
        for (String code : codes) {
            List<Long> rows = jdbcTemplate.query(
                    "select id from sys_permission where permission_code = ? limit 1",
                    (rs, rowNum) -> rs.getLong("id"),
                    code
            );
            if (!rows.isEmpty()) {
                ids.add(rows.get(0));
            }
        }
        return ids;
    }

    private void repairSensitiveWords() {
        List<Long> brokenIds = jdbcTemplate.query(
                "select id, word from sensitive_word",
                (rs, rowNum) -> new SensitiveWordRow(rs.getLong("id"), rs.getString("word"))
        ).stream()
                .filter(row -> looksMojibake(row.word()))
                .map(SensitiveWordRow::id)
                .toList();
        for (Long id : brokenIds) {
            jdbcTemplate.update("delete from sensitive_word where id = ?", id);
        }

        List<SensitiveWordSeed> words = List.of(
                new SensitiveWordSeed("恶意刷分", 2),
                new SensitiveWordSeed("人身攻击", 3),
                new SensitiveWordSeed("剧透辱骂", 2)
        );
        for (SensitiveWordSeed word : words) {
            jdbcTemplate.update("""
                    insert into sensitive_word (word, severity)
                    values (?, ?)
                    on duplicate key update severity = values(severity)
                    """, word.word(), word.severity());
        }
    }

    private boolean looksMojibake(String value) {
        return value != null && value.matches(".*[ÃÂäåæèéç].*");
    }

    private record RoleName(String roleCode, String roleName) {
    }

    private record PermissionSeed(String code, String name, String type) {
    }

    private record SensitiveWordRow(Long id, String word) {
    }

    private record SensitiveWordSeed(String word, int severity) {
    }
}
