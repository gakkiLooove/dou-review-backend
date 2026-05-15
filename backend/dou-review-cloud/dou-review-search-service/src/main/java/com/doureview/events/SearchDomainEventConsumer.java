package com.doureview.events;

import com.doureview.config.RabbitConfig;
import com.doureview.modules.search.service.SearchIndexService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SearchDomainEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(SearchDomainEventConsumer.class);
    private static final String CONSUMER = "search";

    private final EventIdempotencyService idempotencyService;
    private final SearchIndexService searchIndexService;

    public SearchDomainEventConsumer(EventIdempotencyService idempotencyService,
                                     SearchIndexService searchIndexService) {
        this.idempotencyService = idempotencyService;
        this.searchIndexService = searchIndexService;
    }

    @RabbitListener(queues = RabbitConfig.SEARCH_QUEUE)
    public void consume(DomainEvent event) {
        if (event == null || event.getEventId() == null || !idempotencyService.markProcessing(CONSUMER, event.getEventId())) {
            return;
        }
        try {
            switch (event.getEventType()) {
                case DomainEventTypes.MOVIE_CHANGED -> indexMovie(event);
                case DomainEventTypes.REVIEW_CREATED, DomainEventTypes.REVIEW_MODERATED -> indexReview(event);
                case DomainEventTypes.REPORT_DECIDED -> indexReportTarget(event);
                default -> log.debug("Ignored search domain event type={}", event.getEventType());
            }
        } catch (Exception ex) {
            log.warn("Search domain event consume failed, eventType={}, eventId={}: {}",
                    event.getEventType(), event.getEventId(), ex.getMessage());
        }
    }

    private void indexMovie(DomainEvent event) {
        if (event.getMovieId() != null) {
            searchIndexService.indexMovie(event.getMovieId());
        }
    }

    private void indexReview(DomainEvent event) {
        if (event.getReviewId() != null) {
            searchIndexService.indexReview(event.getReviewId());
        }
    }

    private void indexReportTarget(DomainEvent event) {
        if ("REVIEW".equals(event.getTargetType()) && event.getTargetId() != null) {
            searchIndexService.indexReview(event.getTargetId());
        }
    }
}
