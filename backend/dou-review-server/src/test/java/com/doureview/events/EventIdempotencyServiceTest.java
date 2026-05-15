package com.doureview.events;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventIdempotencyServiceTest {

    @Test
    void localFallbackRejectsDuplicateEventId() {
        EventIdempotencyService service = new EventIdempotencyService(null);

        assertTrue(service.markProcessing("event-1"));
        assertFalse(service.markProcessing("event-1"));
    }
}
