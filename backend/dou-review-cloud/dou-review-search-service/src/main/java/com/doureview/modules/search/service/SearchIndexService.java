package com.doureview.modules.search.service;

import com.doureview.modules.search.vo.SearchResultVO;

import java.util.List;

public interface SearchIndexService {

    List<SearchResultVO> search(String keyword, int limit);

    void indexMovie(Long movieId);

    void indexReview(Long reviewId);

    void deleteMovie(Long movieId);

    void deleteReview(Long reviewId);

    void rebuildAll();
}
