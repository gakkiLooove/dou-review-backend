package com.doureview.events;

import com.doureview.config.RabbitConfig;
import com.doureview.modules.recommendation.entity.RecommendFeedback;
import com.doureview.modules.recommendation.mapper.RecommendFeedbackMapper;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.mapper.ReviewMapper;
import com.doureview.modules.search.service.SearchIndexService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class DomainEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(DomainEventConsumer.class);

    private final EventIdempotencyService idempotencyService;
    private final SearchIndexService searchIndexService;
    private final RecommendFeedbackMapper recommendFeedbackMapper;
    private final ReviewMapper reviewMapper;

    public DomainEventConsumer(EventIdempotencyService idempotencyService,
                               SearchIndexService searchIndexService,
                               RecommendFeedbackMapper recommendFeedbackMapper,
                               ReviewMapper reviewMapper) {
        this.idempotencyService = idempotencyService;
        this.searchIndexService = searchIndexService;
        this.recommendFeedbackMapper = recommendFeedbackMapper;
        this.reviewMapper = reviewMapper;
    }

    @RabbitListener(queues = RabbitConfig.DOMAIN_QUEUE)
    public void consume(DomainEvent event) {
        if (event == null || event.getEventId() == null || !idempotencyService.markProcessing(event.getEventId())) {
            return;
        }
        try {
            switch (event.getEventType()) {
                case DomainEventTypes.MOVIE_CHANGED -> searchIndexService.indexMovie(event.getMovieId());
                case DomainEventTypes.REVIEW_CREATED, DomainEventTypes.REVIEW_MODERATED -> searchIndexService.indexReview(event.getReviewId());
                case DomainEventTypes.INTERACTION_CHANGED, DomainEventTypes.COMMENT_CREATED -> recordRecommendationFeedback(event);
                case DomainEventTypes.REPORT_DECIDED -> {
                    if ("REVIEW".equals(event.getTargetType())) {
                        searchIndexService.indexReview(event.getTargetId());
                    }
                }
                default -> log.debug("Ignored domain event type={}", event.getEventType());
            }
        } catch (Exception ex) {
            log.warn("Domain event consume failed, eventType={}, eventId={}: {}", event.getEventType(), event.getEventId(), ex.getMessage());
        }
    }

    private void recordRecommendationFeedback(DomainEvent event) {
        Long movieId = event.getMovieId();
        if (movieId == null && event.getReviewId() != null) {
            Review review = reviewMapper.selectById(event.getReviewId());
            movieId = review == null ? null : review.getMovieId();
        }
        if (movieId == null || event.getActorId() == null) {
            return;
        }
        RecommendFeedback feedback = new RecommendFeedback();
        feedback.setUserId(event.getActorId());
        feedback.setMovieId(movieId);
        feedback.setEventType(event.getAction() == null ? event.getEventType() : event.getAction());
        feedback.setEventValue(eventValue(event.getAction()));
        recommendFeedbackMapper.insert(feedback);
    }

    private Double eventValue(String action) {
        if ("LIKE".equals(action) || "FAVORITE".equals(action)) {
            return 2.0;
        }
        if ("COMMENT".equals(action)) {
            return 3.0;
        }
        if ("UNLIKE".equals(action) || "UNFAVORITE".equals(action)) {
            return -1.0;
        }
        return 1.0;
    }
}
