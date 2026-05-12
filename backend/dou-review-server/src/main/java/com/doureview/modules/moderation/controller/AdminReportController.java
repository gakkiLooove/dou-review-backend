package com.doureview.modules.moderation.controller;

import com.doureview.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/reports")
public class AdminReportController {

    @GetMapping
    public Result<Map<String, Object>> queryReports() {
        return Result.success(Map.of("message", "report queue entry"));
    }
}
