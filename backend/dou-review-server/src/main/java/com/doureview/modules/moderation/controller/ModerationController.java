package com.doureview.modules.moderation.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.moderation.dto.ModerateReviewDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/reviews")
public class ModerationController {

    @PutMapping("/{reviewId}/moderate")
    public Result<Map<String, Object>> moderate(@PathVariable Long reviewId, @Valid @RequestBody ModerateReviewDTO dto) {
        return Result.success(Map.of("reviewId", reviewId, "action", dto.getAction()));
    }
}
