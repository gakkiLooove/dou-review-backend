package com.doureview.modules.moderation.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.moderation.entity.SensitiveWord;
import com.doureview.modules.moderation.service.ModerationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/config")
public class AdminConfigController {

    private final ModerationService moderationService;

    public AdminConfigController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @GetMapping("/sensitive-words")
    public Result<List<SensitiveWord>> querySensitiveWords() {
        return Result.success(moderationService.querySensitiveWords());
    }
}
