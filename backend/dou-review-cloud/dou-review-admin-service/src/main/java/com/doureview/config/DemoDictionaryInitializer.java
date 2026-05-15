package com.doureview.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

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

    private record SensitiveWordRow(Long id, String word) {
    }

    private record SensitiveWordSeed(String word, int severity) {
    }
}
