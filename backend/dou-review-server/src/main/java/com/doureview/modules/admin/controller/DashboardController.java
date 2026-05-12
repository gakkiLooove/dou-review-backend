package com.doureview.modules.admin.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.admin.vo.DashboardMetricsVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class DashboardController {

    @GetMapping("/metrics")
    public Result<DashboardMetricsVO> queryMetrics() {
        return Result.success(new DashboardMetricsVO(1000L, 5000L, 12L));
    }
}
