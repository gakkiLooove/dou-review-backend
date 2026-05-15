package com.doureview.modules.moderation.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.moderation.dto.CreateReportDTO;
import com.doureview.modules.moderation.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/reports")
public class UserReportController {

    private final ReportService reportService;

    public UserReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public Result<Map<String, Object>> createReport(@Valid @RequestBody CreateReportDTO dto) {
        Long reportId = reportService.createReport(dto);
        return Result.success(Map.of("accepted", true, "reportId", reportId, "targetType", dto.getTargetType(), "targetId", dto.getTargetId()));
    }
}
