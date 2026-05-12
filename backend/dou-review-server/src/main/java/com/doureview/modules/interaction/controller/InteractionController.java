package com.doureview.modules.interaction.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.interaction.dto.FavoriteDTO;
import com.doureview.modules.interaction.dto.LikeDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user/interactions")
public class InteractionController {

    @PostMapping("/likes")
    public Result<Map<String, Object>> like(@Valid @RequestBody LikeDTO dto) {
        return Result.success(Map.of("liked", true, "reviewId", dto.getReviewId()));
    }

    @PostMapping("/favorites")
    public Result<Map<String, Object>> favorite(@Valid @RequestBody FavoriteDTO dto) {
        return Result.success(Map.of("favorited", true, "reviewId", dto.getReviewId()));
    }
}
