package com.doureview.modules.admin.controller;

import com.doureview.common.api.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/logs")
public class OperationLogController {

    @GetMapping("/operations")
    public Result<Map<String, Object>> queryOperationLogs() {
        return Result.success(Map.of("message", "operation log query entry"));
    }
}
