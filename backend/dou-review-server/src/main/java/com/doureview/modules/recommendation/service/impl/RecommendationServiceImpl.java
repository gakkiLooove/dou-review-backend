package com.doureview.modules.recommendation.service.impl;

import com.doureview.modules.recommendation.service.RecommendationService;
import com.doureview.modules.recommendation.vo.RecommendationVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Override
    public List<RecommendationVO> queryRecommendations(Long userId) {
        return List.of(
                new RecommendationVO(1L, "hot-score-and-user-interest"),
                new RecommendationVO(2L, "collaborative-filtering")
        );
    }
}
