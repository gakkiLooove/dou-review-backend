package com.doureview.modules.recommendation.controller;

import com.doureview.common.api.Result;
import com.doureview.common.util.SecurityUtil;
import com.doureview.modules.recommendation.service.RecommendationService;
import com.doureview.modules.recommendation.vo.RecommendationVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public Result<List<RecommendationVO>> queryRecommendations() {
        return Result.success(recommendationService.queryRecommendations(SecurityUtil.currentUserId()));
    }
}
