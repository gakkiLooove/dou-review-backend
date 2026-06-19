package com.doureview.common.cache;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public CacheService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public <T> T getOrLoad(String key, Class<T> type, Duration ttl, Supplier<T> loader) {
        Optional<T> cached = get(key, type);
        if (cached.isPresent()) {
            return cached.get();
        }
        T value = loader.get();
        set(key, value, ttl);
        return value;
    }

    public <T> List<T> getListOrLoad(String key, Class<T> elementType, Duration ttl, Supplier<List<T>> loader) {
        Optional<List<T>> cached = getList(key, elementType);
        if (cached.isPresent()) {
            return cached.get();
        }
        List<T> value = loader.get();
        set(key, value, ttl);
        return value;
    }

    public <T> Optional<T> get(String key, Class<T> type) {
        try {
            String raw = redisTemplate.opsForValue().get(key);
            if (raw == null) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(raw, type));
        } catch (Exception ex) {
            log.warn("Redis cache read failed, key={}: {}", key, ex.getMessage());
            return Optional.empty();
        }
    }

    public <T> Optional<List<T>> getList(String key, Class<T> elementType) {
        try {
            String raw = redisTemplate.opsForValue().get(key);
            if (raw == null) {
                return Optional.empty();
            }
            JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, elementType);
            return Optional.of(objectMapper.readValue(raw, type));
        } catch (Exception ex) {
            log.warn("Redis cache list read failed, key={}: {}", key, ex.getMessage());
            return Optional.empty();
        }
    }

    public void set(String key, Object value, Duration ttl) {
        if (value == null) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value), ttl.toSeconds(), TimeUnit.SECONDS);
        } catch (Exception ex) {
            log.warn("Redis cache write failed, key={}: {}", key, ex.getMessage());
        }
    }

    public void delete(String... keys) {
        try {
            redisTemplate.delete(List.of(keys));
        } catch (Exception ex) {
            log.warn("Redis cache delete failed: {}", ex.getMessage());
        }
    }
}
