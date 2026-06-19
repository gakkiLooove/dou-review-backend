package com.doureview.modules.ai.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.ai.dto.MovieAdviceRequest;
import com.doureview.modules.ai.dto.MovieInsightRequest;
import com.doureview.modules.ai.dto.ReviewAssistRequest;
import com.doureview.modules.ai.service.AiService;
import com.doureview.modules.ai.vo.MovieAdviceVO;
import com.doureview.modules.ai.vo.MovieInsightVO;
import com.doureview.modules.ai.vo.ReviewAssistVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user/ai")
public class UserAiController {

    private final AiService aiService;

    public UserAiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/movie-advice")
    public Result<MovieAdviceVO> movieAdvice(@Valid @RequestBody MovieAdviceRequest request) {
        return Result.success(aiService.movieAdvice(request));
    }

    @PostMapping("/movie-insight")
    public Result<MovieInsightVO> movieInsight(@Valid @RequestBody MovieInsightRequest request) {
        return Result.success(aiService.movieInsight(request));
    }

    @PostMapping("/review-assist")
    public Result<ReviewAssistVO> reviewAssist(@Valid @RequestBody ReviewAssistRequest request) {
        return Result.success(aiService.reviewAssist(request));
    }
}
