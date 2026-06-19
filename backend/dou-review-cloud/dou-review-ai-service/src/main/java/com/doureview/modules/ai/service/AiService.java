package com.doureview.modules.ai.service;

import com.doureview.modules.ai.dto.ModerationSummaryRequest;
import com.doureview.modules.ai.dto.MovieAdviceRequest;
import com.doureview.modules.ai.dto.MovieInsightRequest;
import com.doureview.modules.ai.dto.ReviewAssistRequest;
import com.doureview.modules.ai.vo.AiUsageVO;
import com.doureview.modules.ai.vo.ModerationSummaryVO;
import com.doureview.modules.ai.vo.MovieAdviceVO;
import com.doureview.modules.ai.vo.MovieInsightVO;
import com.doureview.modules.ai.vo.ReviewAssistVO;

public interface AiService {

    MovieAdviceVO movieAdvice(MovieAdviceRequest request);

    MovieInsightVO movieInsight(MovieInsightRequest request);

    ReviewAssistVO reviewAssist(ReviewAssistRequest request);

    ModerationSummaryVO moderationSummary(ModerationSummaryRequest request);

    AiUsageVO usage();
}
