package com.doureview.modules.recommendation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.recommendation.entity.RecommendFeedback;
import com.doureview.modules.recommendation.mapper.RecommendFeedbackMapper;
import com.doureview.modules.recommendation.service.RecommendationService;
import com.doureview.modules.recommendation.vo.RecommendationVO;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final MovieMapper movieMapper;
    private final RecommendFeedbackMapper recommendFeedbackMapper;
    private final CacheService cacheService;

    public RecommendationServiceImpl(MovieMapper movieMapper,
                                     RecommendFeedbackMapper recommendFeedbackMapper,
                                     CacheService cacheService) {
        this.movieMapper = movieMapper;
        this.recommendFeedbackMapper = recommendFeedbackMapper;
        this.cacheService = cacheService;
    }

    @Override
    public List<RecommendationVO> queryRecommendations(Long userId) {
        return cacheService.getListOrLoad(CacheKeys.recommendations(userId), RecommendationVO.class, Duration.ofMinutes(5), () -> queryFreshRecommendations(userId));
    }

    private List<RecommendationVO> queryFreshRecommendations(Long userId) {
        Map<Long, Double> feedbackWeight = recommendFeedbackMapper.selectList(new LambdaQueryWrapper<RecommendFeedback>()
                        .eq(RecommendFeedback::getUserId, userId))
                .stream()
                .collect(Collectors.groupingBy(
                        RecommendFeedback::getMovieId,
                        Collectors.summingDouble(item -> item.getEventValue() == null ? 0.0 : item.getEventValue())
                ));
        return movieMapper.selectList(new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
                        .eq(Movie::getIsDeleted, 0)
                        .orderByDesc(Movie::getScore)
                        .orderByDesc(Movie::getId)
                        .last("LIMIT 30"))
                .stream()
                .sorted((left, right) -> Double.compare(score(right, feedbackWeight), score(left, feedbackWeight)))
                .limit(10)
                .map(movie -> new RecommendationVO(movie.getId(), reason(movie, feedbackWeight)))
                .toList();
    }

    private double score(Movie movie, Map<Long, Double> feedbackWeight) {
        double baseScore = movie.getScore() == null ? 0.0 : movie.getScore();
        return baseScore + feedbackWeight.getOrDefault(movie.getId(), 0.0);
    }

    private String reason(Movie movie, Map<Long, Double> feedbackWeight) {
        if (feedbackWeight.getOrDefault(movie.getId(), 0.0) > 0) {
            return "基于你的点赞、收藏和评论行为推荐";
        }
        return "基于高评分与近期热度的规则推荐";
    }
}
