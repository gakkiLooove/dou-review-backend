package com.doureview.modules.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.entity.ReviewContent;
import com.doureview.modules.review.mapper.ReviewContentMapper;
import com.doureview.modules.review.mapper.ReviewMapper;
import com.doureview.modules.search.dto.SearchQueryDTO;
import com.doureview.modules.search.service.SearchIndexService;
import com.doureview.modules.search.service.SearchService;
import com.doureview.modules.search.vo.SearchResultVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SearchServiceImpl implements SearchService {

    private static final int REVIEW_APPROVED = 1;

    private final MovieMapper movieMapper;
    private final ReviewMapper reviewMapper;
    private final ReviewContentMapper reviewContentMapper;
    private final SearchIndexService searchIndexService;

    public SearchServiceImpl(MovieMapper movieMapper,
                             ReviewMapper reviewMapper,
                             ReviewContentMapper reviewContentMapper,
                             SearchIndexService searchIndexService) {
        this.movieMapper = movieMapper;
        this.reviewMapper = reviewMapper;
        this.reviewContentMapper = reviewContentMapper;
        this.searchIndexService = searchIndexService;
    }

    @Override
    public List<SearchResultVO> search(SearchQueryDTO dto) {
        if (!StringUtils.hasText(dto.getKeyword())) {
            throw new BizException(ErrorCode.BAD_REQUEST, "Keyword is required");
        }
        String keyword = dto.getKeyword().trim();
        int limit = Math.min(dto.getPageSize() == null ? 10 : Math.max(dto.getPageSize(), 1), 50);

        List<SearchResultVO> esResults = searchIndexService.search(keyword, limit);
        if (!esResults.isEmpty()) {
            return esResults;
        }

        List<SearchResultVO> results = new ArrayList<>();
        movieMapper.selectList(new LambdaQueryWrapper<Movie>()
                        .eq(Movie::getStatus, 1)
                        .eq(Movie::getIsDeleted, 0)
                        .and(query -> query.like(Movie::getTitle, keyword).or().like(Movie::getSummary, keyword))
                        .orderByDesc(Movie::getScore)
                        .last("LIMIT " + limit))
                .forEach(movie -> results.add(new SearchResultVO("movie", movie.getId(), movie.getTitle())));

        List<ReviewContent> matchedContents = reviewContentMapper.selectList(new LambdaQueryWrapper<ReviewContent>()
                .like(ReviewContent::getContent, keyword)
                .last("LIMIT " + limit));
        if (!matchedContents.isEmpty()) {
            Map<Long, ReviewContent> contentMap = matchedContents.stream()
                    .collect(Collectors.toMap(ReviewContent::getReviewId, Function.identity(), (a, b) -> a));
            List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                    .in(Review::getId, contentMap.keySet())
                    .eq(Review::getStatus, REVIEW_APPROVED)
                    .eq(Review::getIsDeleted, 0));
            reviews.forEach(review -> {
                ReviewContent content = contentMap.get(review.getId());
                String title = content == null ? "影评" : summarize(content.getContent());
                results.add(new SearchResultVO("review", review.getId(), title));
            });
        }
        return results.stream().limit(limit).toList();
    }

    private String summarize(String content) {
        if (content == null) {
            return "影评";
        }
        String normalized = content.replaceAll("\\s+", " ").trim();
        return normalized.length() <= 40 ? normalized : normalized.substring(0, 40) + "...";
    }
}
