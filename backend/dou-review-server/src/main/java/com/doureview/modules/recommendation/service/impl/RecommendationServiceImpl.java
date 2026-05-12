package com.doureview.modules.recommendation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.recommendation.service.RecommendationService;
import com.doureview.modules.recommendation.vo.RecommendationVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final MovieMapper movieMapper;

    public RecommendationServiceImpl(MovieMapper movieMapper) {
        this.movieMapper = movieMapper;
    }

    @Override
    public List<RecommendationVO> queryRecommendations(Long userId) {
        return movieMapper.selectList(new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
                        .eq(Movie::getIsDeleted, 0)
                        .orderByDesc(Movie::getScore)
                        .orderByDesc(Movie::getId)
                        .last("LIMIT 10"))
                .stream()
                .map(movie -> new RecommendationVO(movie.getId(), "基于高评分与近期热度的规则推荐"))
                .toList();
    }
}
