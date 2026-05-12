package com.doureview.modules.moderation.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.moderation.dto.CreateReportDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/reports")
public class UserReportController {

    @PostMapping
    public Result<Map<String, Object>> createReport(@Valid @RequestBody CreateReportDTO dto) {
        return Result.success(Map.of("accepted", true, "targetType", dto.getTargetType(), "targetId", dto.getTargetId()));
    }
}
