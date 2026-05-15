package com.doureview.modules.ai.service.impl;

import com.doureview.modules.ai.vo.AiUsageSceneVO;
import com.doureview.modules.ai.vo.AiUsageVO;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AiLogRepository {

    private static final Logger log = LoggerFactory.getLogger(AiLogRepository.class);

    private final JdbcTemplate jdbcTemplate;

    public AiLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initTable() {
        try {
            jdbcTemplate.execute("""
                    create table if not exists ai_interaction_log (
                        id bigint primary key auto_increment,
                        user_id bigint null,
                        role_code varchar(64) null,
                        scenario varchar(64) not null,
                        input_summary varchar(512) null,
                        output_summary varchar(1024) null,
                        status varchar(32) not null,
                        latency_ms bigint not null default 0,
                        error_message varchar(512) null,
                        created_at datetime not null default current_timestamp,
                        index idx_ai_log_created_at (created_at),
                        index idx_ai_log_scenario (scenario)
                    ) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_0900_ai_ci
                    """);
        } catch (Exception ex) {
            log.warn("AI log table init skipped: {}", ex.getMessage());
        }
    }

    public void save(Long userId,
                     String roleCode,
                     String scenario,
                     String inputSummary,
                     String outputSummary,
                     String status,
                     long latencyMs,
                     String errorMessage) {
        try {
            jdbcTemplate.update("""
                            insert into ai_interaction_log
                            (user_id, role_code, scenario, input_summary, output_summary, status, latency_ms, error_message)
                            values (?, ?, ?, ?, ?, ?, ?, ?)
                            """,
                    userId,
                    roleCode,
                    scenario,
                    cut(inputSummary, 512),
                    cut(outputSummary, 1024),
                    status,
                    latencyMs,
                    cut(errorMessage, 512));
        } catch (Exception ex) {
            log.warn("AI log write failed, scenario={}: {}", scenario, ex.getMessage());
        }
    }

    public AiUsageVO usageToday() {
        try {
            List<AiUsageSceneVO> scenes = jdbcTemplate.query("""
                            select scenario,
                                   count(*) as calls,
                                   sum(case when status = 'FAILED' then 1 else 0 end) as failed_calls,
                                   coalesce(avg(latency_ms), 0) as avg_latency
                            from ai_interaction_log
                            where created_at >= current_date()
                            group by scenario
                            order by calls desc
                            """,
                    (rs, rowNum) -> mapScene(rs));
            long calls = scenes.stream().mapToLong(AiUsageSceneVO::calls).sum();
            long failed = scenes.stream().mapToLong(AiUsageSceneVO::failedCalls).sum();
            long avg = scenes.isEmpty() ? 0 : Math.round(scenes.stream().mapToLong(AiUsageSceneVO::averageLatencyMs).average().orElse(0));
            return new AiUsageVO(calls, failed, avg, scenes);
        } catch (Exception ex) {
            log.warn("AI usage query failed: {}", ex.getMessage());
            return new AiUsageVO(0, 0, 0, List.of());
        }
    }

    private AiUsageSceneVO mapScene(ResultSet rs) throws SQLException {
        return new AiUsageSceneVO(
                rs.getString("scenario"),
                rs.getLong("calls"),
                rs.getLong("failed_calls"),
                Math.round(rs.getDouble("avg_latency"))
        );
    }

    private String cut(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
