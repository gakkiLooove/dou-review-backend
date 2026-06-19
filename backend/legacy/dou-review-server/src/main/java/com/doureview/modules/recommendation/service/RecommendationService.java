package com.doureview.modules.recommendation.service;

import com.doureview.modules.recommendation.vo.RecommendationVO;

import java.util.List;

public interface RecommendationService {

    List<RecommendationVO> queryRecommendations(Long userId);
}
