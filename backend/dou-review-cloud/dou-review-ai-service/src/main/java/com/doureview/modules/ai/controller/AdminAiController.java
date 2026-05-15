package com.doureview.modules.ai.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.ai.dto.ModerationSummaryRequest;
import com.doureview.modules.ai.service.AiService;
import com.doureview.modules.ai.vo.AiUsageVO;
import com.doureview.modules.ai.vo.ModerationSummaryVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/ai")
public class AdminAiController {

    private final AiService aiService;

    public AdminAiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/moderation-summary")
    public Result<ModerationSummaryVO> moderationSummary(@Valid @RequestBody ModerationSummaryRequest request) {
        return Result.success(aiService.moderationSummary(request));
    }

    @GetMapping("/usage")
    public Result<AiUsageVO> usage() {
        return Result.success(aiService.usage());
    }
}
