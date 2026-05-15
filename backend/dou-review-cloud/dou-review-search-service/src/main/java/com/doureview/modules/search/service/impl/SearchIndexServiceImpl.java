package com.doureview.modules.search.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.doureview.modules.content.entity.Movie;
import com.doureview.modules.content.mapper.MovieMapper;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.entity.ReviewContent;
import com.doureview.modules.review.mapper.ReviewContentMapper;
import com.doureview.modules.review.mapper.ReviewMapper;
import com.doureview.modules.search.document.SearchDocument;
import com.doureview.modules.search.service.SearchIndexService;
import com.doureview.modules.search.vo.SearchResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SearchIndexServiceImpl implements SearchIndexService {

    private static final Logger log = LoggerFactory.getLogger(SearchIndexServiceImpl.class);
    private static final String INDEX = "dou_review_search";
    private static final int NOT_DELETED = 0;
    private static final int REVIEW_APPROVED = 1;

    private final ElasticsearchClient elasticsearchClient;
    private final MovieMapper movieMapper;
    private final ReviewMapper reviewMapper;
    private final ReviewContentMapper reviewContentMapper;

    public SearchIndexServiceImpl(ElasticsearchClient elasticsearchClient,
                                  MovieMapper movieMapper,
                                  ReviewMapper reviewMapper,
                                  ReviewContentMapper reviewContentMapper) {
        this.elasticsearchClient = elasticsearchClient;
        this.movieMapper = movieMapper;
        this.reviewMapper = reviewMapper;
        this.reviewContentMapper = reviewContentMapper;
    }

    @Override
    public List<SearchResultVO> search(String keyword, int limit) {
        if (!StringUtils.hasText(keyword)) {
            return List.of();
        }
        try {
            Query query = Query.of(q -> q.bool(b -> b
                    .must(m -> m.multiMatch(mm -> mm.query(keyword).fields("title", "summary", "content")))
                    .filter(f -> f.term(t -> t.field("status").value(1)))
            ));
            SearchResponse<SearchDocument> response = elasticsearchClient.search(s -> s
                    .index(INDEX)
                    .query(query)
                    .size(limit), SearchDocument.class);
            return response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(doc -> doc != null && doc.getRefId() != null)
                    .map(doc -> new SearchResultVO(doc.getType(), doc.getRefId(), doc.getTitle()))
                    .toList();
        } catch (Exception ex) {
            log.warn("Elasticsearch search unavailable, keyword={}: {}", keyword, ex.getMessage());
            return List.of();
        }
    }

    @Override
    public void indexMovie(Long movieId) {
        Movie movie = movieMapper.selectOne(new LambdaQueryWrapper<Movie>()
                .eq(Movie::getId, movieId)
                .eq(Movie::getIsDeleted, NOT_DELETED));
        if (movie == null || movie.getStatus() == null || movie.getStatus() != 1) {
            deleteMovie(movieId);
            return;
        }
        SearchDocument doc = new SearchDocument();
        doc.setId(movieDocId(movieId));
        doc.setType("movie");
        doc.setRefId(movie.getId());
        doc.setTitle(movie.getTitle());
        doc.setSummary(movie.getSummary());
        doc.setContent(movie.getSummary());
        doc.setStatus(movie.getStatus());
        doc.setScore(movie.getScore());
        index(doc);
    }

    @Override
    public void indexReview(Long reviewId) {
        Review review = reviewMapper.selectOne(new LambdaQueryWrapper<Review>()
                .eq(Review::getId, reviewId)
                .eq(Review::getIsDeleted, NOT_DELETED));
        if (review == null || review.getStatus() == null || review.getStatus() != REVIEW_APPROVED) {
            deleteReview(reviewId);
            return;
        }
        ReviewContent content = reviewContentMapper.selectOne(new LambdaQueryWrapper<ReviewContent>()
                .eq(ReviewContent::getReviewId, reviewId)
                .orderByDesc(ReviewContent::getVersionNo)
                .last("LIMIT 1"));
        Movie movie = movieMapper.selectById(review.getMovieId());
        SearchDocument doc = new SearchDocument();
        doc.setId(reviewDocId(reviewId));
        doc.setType("review");
        doc.setRefId(review.getId());
        doc.setTitle(movie == null ? "影评" : movie.getTitle() + " 影评");
        doc.setSummary(movie == null ? null : movie.getSummary());
        doc.setContent(content == null ? "" : content.getContent());
        doc.setStatus(review.getStatus());
        doc.setScore(review.getRating() == null ? 0.0 : review.getRating().doubleValue());
        index(doc);
    }

    @Override
    public void deleteMovie(Long movieId) {
        delete(movieDocId(movieId));
    }

    @Override
    public void deleteReview(Long reviewId) {
        delete(reviewDocId(reviewId));
    }

    @Override
    public void rebuildAll() {
        movieMapper.selectList(new LambdaQueryWrapper<Movie>().eq(Movie::getIsDeleted, NOT_DELETED))
                .forEach(movie -> indexMovie(movie.getId()));
        reviewMapper.selectList(new LambdaQueryWrapper<Review>().eq(Review::getIsDeleted, NOT_DELETED))
                .forEach(review -> indexReview(review.getId()));
    }

    private void index(SearchDocument doc) {
        try {
            elasticsearchClient.index(i -> i.index(INDEX).id(doc.getId()).document(doc));
        } catch (Exception ex) {
            log.warn("Elasticsearch index failed, id={}: {}", doc.getId(), ex.getMessage());
        }
    }

    private void delete(String docId) {
        try {
            elasticsearchClient.delete(d -> d.index(INDEX).id(docId));
        } catch (Exception ex) {
            log.warn("Elasticsearch delete skipped, id={}: {}", docId, ex.getMessage());
        }
    }

    private String movieDocId(Long movieId) {
        return "movie-" + movieId;
    }

    private String reviewDocId(Long reviewId) {
        return "review-" + reviewId;
    }
}
