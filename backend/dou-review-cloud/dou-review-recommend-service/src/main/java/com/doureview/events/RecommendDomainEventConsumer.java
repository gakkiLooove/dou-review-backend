package com.doureview.events;

import com.doureview.common.cache.CacheKeys;
import com.doureview.common.cache.CacheService;
import com.doureview.config.RabbitConfig;
import com.doureview.modules.recommendation.entity.RecommendFeedback;
import com.doureview.modules.recommendation.mapper.RecommendFeedbackMapper;
import com.doureview.modules.review.entity.Review;
import com.doureview.modules.review.mapper.ReviewMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RecommendDomainEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(RecommendDomainEventConsumer.class);
    private static final String CONSUMER = "recommend";

    private final EventIdempotencyService idempotencyService;
    private final RecommendFeedbackMapper recommendFeedbackMapper;
    private final ReviewMapper reviewMapper;
    private final CacheService cacheService;

    public RecommendDomainEventConsumer(EventIdempotencyService idempotencyService,
                                        RecommendFeedbackMapper recommendFeedbackMapper,
                                        ReviewMapper reviewMapper,
                                        CacheService cacheService) {
        this.idempotencyService = idempotencyService;
        this.recommendFeedbackMapper = recommendFeedbackMapper;
        this.reviewMapper = reviewMapper;
        this.cacheService = cacheService;
    }

    @RabbitListener(queues = RabbitConfig.RECOMMEND_QUEUE)
    public void consume(DomainEvent event) {
        if (event == null || event.getEventId() == null || !idempotencyService.markProcessing(CONSUMER, event.getEventId())) {
            return;
        }
        try {
            switch (event.getEventType()) {
                case DomainEventTypes.INTERACTION_CHANGED, DomainEventTypes.COMMENT_CREATED -> recordRecommendationFeedback(event);
                default -> log.debug("Ignored recommend domain event type={}", event.getEventType());
            }
        } catch (Exception ex) {
            log.warn("Recommend domain event consume failed, eventType={}, eventId={}: {}",
                    event.getEventType(), event.getEventId(), ex.getMessage());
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
        cacheService.delete(CacheKeys.recommendations(event.getActorId()));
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
