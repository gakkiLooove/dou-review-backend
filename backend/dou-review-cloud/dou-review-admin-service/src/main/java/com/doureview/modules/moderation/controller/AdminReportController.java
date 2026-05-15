package com.doureview.modules.moderation.controller;

import com.doureview.common.api.PageVO;
import com.doureview.common.api.Result;
import com.doureview.modules.moderation.dto.DecideReportDTO;
import com.doureview.modules.moderation.dto.ReportQueryDTO;
import com.doureview.modules.moderation.service.ModerationService;
import com.doureview.modules.moderation.vo.ReportVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/reports")
public class AdminReportController {

    private final ModerationService moderationService;

    public AdminReportController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @GetMapping
    public Result<PageVO<ReportVO>> queryReports(@ModelAttribute ReportQueryDTO dto) {
        return Result.success(moderationService.queryReports(dto));
    }

    @PutMapping("/{reportId}/decision")
    public Result<Void> decideReport(@PathVariable("reportId") Long reportId, @Valid @RequestBody DecideReportDTO dto) {
        moderationService.decideReport(reportId, dto);
        return Result.success(null);
    }
}
