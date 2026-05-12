package com.doureview.modules.analytics.controller;

import com.doureview.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/analytics")
public class AnalyticsController {

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(Map.of("pv", 10000, "uv", 3000));
    }
}
