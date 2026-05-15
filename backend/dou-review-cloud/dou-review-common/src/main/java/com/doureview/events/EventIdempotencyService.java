package com.doureview.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class EventIdempotencyService {

    private static final Logger log = LoggerFactory.getLogger(EventIdempotencyService.class);
    private static final Duration EVENT_TTL = Duration.ofDays(7);

    private final Set<String> localProcessed = ConcurrentHashMap.newKeySet();
    private final StringRedisTemplate redisTemplate;

    public EventIdempotencyService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean markProcessing(String eventId) {
        String key = "dou-review:event:processed:" + eventId;
        return markKey(key);
    }

    public boolean markProcessing(String consumer, String eventId) {
        String key = "dou-review:event:processed:" + consumer + ":" + eventId;
        return markKey(key);
    }

    private boolean markKey(String key) {
        try {
            Boolean first = redisTemplate.opsForValue().setIfAbsent(key, "1", EVENT_TTL.toDays(), TimeUnit.DAYS);
            return Boolean.TRUE.equals(first);
        } catch (Exception ex) {
            log.warn("Redis event idempotency unavailable, fallback local set: {}", ex.getMessage());
            return localProcessed.add(key);
        }
    }
}
