package com.doureview.modules.auth.service.impl;

import com.doureview.common.constants.ErrorCode;
import com.doureview.common.exception.BizException;
import com.doureview.modules.auth.service.SmsCodeService;
import com.doureview.modules.auth.sms.SmsCodeScene;
import com.doureview.modules.auth.sms.SmsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class SmsCodeServiceImpl implements SmsCodeService {

    private static final Logger log = LoggerFactory.getLogger(SmsCodeServiceImpl.class);
    private static final Duration CODE_TTL = Duration.ofMinutes(5);
    private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);
    private static final int MAX_VERIFY_FAILURES = 5;

    private final SecureRandom random = new SecureRandom();
    private final Map<String, LocalCodeRecord> localCodes = new ConcurrentHashMap<>();
    private final StringRedisTemplate redisTemplate;
    private final SmsProvider smsProvider;

    public SmsCodeServiceImpl(StringRedisTemplate redisTemplate, SmsProvider smsProvider) {
        this.redisTemplate = redisTemplate;
        this.smsProvider = smsProvider;
    }

    @Override
    public void sendCode(String mobile, SmsCodeScene scene) {
        String code = String.valueOf(100000 + random.nextInt(900000));
        String codeKey = codeKey(mobile, scene);
        String cooldownKey = cooldownKey(mobile, scene);
        if (redisTemplate == null) {
            sendLocalCode(mobile, scene, code, codeKey);
            smsProvider.sendCode(mobile, code, scene);
            return;
        }
        try {
            Boolean locked = redisTemplate.opsForValue()
                    .setIfAbsent(cooldownKey, "1", SEND_INTERVAL.getSeconds(), TimeUnit.SECONDS);
            if (Boolean.FALSE.equals(locked)) {
                throw new BizException(ErrorCode.BAD_REQUEST, "SMS code was sent recently");
            }
            redisTemplate.opsForValue().set(codeKey, code, CODE_TTL.getSeconds(), TimeUnit.SECONDS);
            redisTemplate.delete(failureKey(mobile, scene));
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("Redis is unavailable for SMS code, fallback to local memory: {}", ex.getMessage());
            sendLocalCode(mobile, scene, code, codeKey);
        }
        smsProvider.sendCode(mobile, code, scene);
    }

    @Override
    public void consumeCode(String mobile, SmsCodeScene scene, String code) {
        if (!StringUtils.hasText(code)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code is required");
        }
        if (redisTemplate == null) {
            consumeLocalCode(mobile, scene, code);
            return;
        }
        try {
            consumeRedisCode(mobile, scene, code);
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("Redis is unavailable while verifying SMS code, fallback to local memory: {}", ex.getMessage());
            consumeLocalCode(mobile, scene, code);
        }
    }

    private void sendLocalCode(String mobile, SmsCodeScene scene, String code, String codeKey) {
        LocalCodeRecord existing = localCodes.get(codeKey);
        Instant now = Instant.now();
        if (existing != null && now.isBefore(existing.lastSentAt().plus(SEND_INTERVAL))) {
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code was sent recently");
        }
        localCodes.put(codeKey, new LocalCodeRecord(code, now, now.plus(CODE_TTL), 0));
    }

    private void consumeRedisCode(String mobile, SmsCodeScene scene, String code) {
        String codeKey = codeKey(mobile, scene);
        String failureKey = failureKey(mobile, scene);
        String stored = redisTemplate.opsForValue().get(codeKey);
        if (!StringUtils.hasText(stored)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code is expired");
        }
        String failureCountValue = redisTemplate.opsForValue().get(failureKey);
        int failureCount = failureCountValue == null ? 0 : Integer.parseInt(failureCountValue);
        if (failureCount >= MAX_VERIFY_FAILURES) {
            redisTemplate.delete(codeKey);
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code failed too many times");
        }
        if (!stored.equals(code)) {
            Long failures = redisTemplate.opsForValue().increment(failureKey);
            redisTemplate.expire(failureKey, CODE_TTL);
            if (failures != null && failures >= MAX_VERIFY_FAILURES) {
                redisTemplate.delete(codeKey);
            }
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code is incorrect");
        }
        redisTemplate.delete(codeKey);
        redisTemplate.delete(failureKey);
    }

    private void consumeLocalCode(String mobile, SmsCodeScene scene, String code) {
        String key = codeKey(mobile, scene);
        LocalCodeRecord record = localCodes.get(key);
        if (record == null || Instant.now().isAfter(record.expiresAt())) {
            localCodes.remove(key);
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code is expired");
        }
        if (record.failureCount() >= MAX_VERIFY_FAILURES) {
            localCodes.remove(key);
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code failed too many times");
        }
        if (!record.code().equals(code)) {
            localCodes.put(key, record.withFailureCount(record.failureCount() + 1));
            throw new BizException(ErrorCode.BAD_REQUEST, "SMS code is incorrect");
        }
        localCodes.remove(key);
    }

    private String codeKey(String mobile, SmsCodeScene scene) {
        return "dou-review:sms:" + scene.name() + ":" + mobile;
    }

    private String cooldownKey(String mobile, SmsCodeScene scene) {
        return "dou-review:sms:cooldown:" + scene.name() + ":" + mobile;
    }

    private String failureKey(String mobile, SmsCodeScene scene) {
        return "dou-review:sms:fail:" + scene.name() + ":" + mobile;
    }

    private record LocalCodeRecord(String code, Instant lastSentAt, Instant expiresAt, int failureCount) {
        LocalCodeRecord withFailureCount(int nextFailureCount) {
            return new LocalCodeRecord(code, lastSentAt, expiresAt, nextFailureCount);
        }
    }
}
