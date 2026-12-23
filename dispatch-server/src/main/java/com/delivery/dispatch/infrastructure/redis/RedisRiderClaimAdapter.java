package com.delivery.dispatch.infrastructure.redis;

import com.delivery.dispatch.application.port.RiderClaimPort;
import com.delivery.dispatch.domain.exception.DispatchErrorCode;
import lib.web.error.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * 콜 선점 판정 (Redis Lua). 스크립트는 resources/scripts/*.lua
 *
 * Redis 키 (기획서 "Redis 키")
 *   dispatch:order:{orderId}:rider    배정된 riderId 또는 CANCELLED (TTL 1일)
 *   dispatch:rider:{riderId}:active   라이더의 진행 중 배달 건수
 *
 * Redis 장애·타임아웃 → 재시도 없이 503 (DB로 우회하지 않는다)
 */
@Slf4j
@Component
public class RedisRiderClaimAdapter implements RiderClaimPort {

    private static final String ORDER_KEY = "dispatch:order:%s:rider";
    private static final String RIDER_ACTIVE_KEY = "dispatch:rider:%s:active";

    private static final RedisScript<Long> ACCEPT =
            RedisScript.of(new ClassPathResource("scripts/dispatch_accept.lua"), Long.class);
    private static final RedisScript<Long> RELEASE =
            RedisScript.of(new ClassPathResource("scripts/dispatch_release.lua"), Long.class);
    private static final RedisScript<Long> FINISH =
            RedisScript.of(new ClassPathResource("scripts/dispatch_finish.lua"), Long.class);

    private final StringRedisTemplate redisTemplate;
    private final int riderActiveLimit;

    public RedisRiderClaimAdapter(StringRedisTemplate redisTemplate,
                                  @Value("${custom.dispatch.rider-active-limit:3}") int riderActiveLimit) {
        this.redisTemplate = redisTemplate;
        this.riderActiveLimit = riderActiveLimit;
    }

    @Override
    public ClaimResult claim(UUID orderId, UUID riderId) {
        Long result = execute(ACCEPT, List.of(orderKey(orderId), riderKey(riderId)),
                riderId.toString(), String.valueOf(riderActiveLimit));

        return switch (result == null ? 0 : result.intValue()) {
            case 1 -> ClaimResult.WON;
            case -1 -> ClaimResult.LIMIT_EXCEEDED;
            case -3 -> ClaimResult.CANCELLED;
            default -> ClaimResult.ALREADY_ASSIGNED;
        };
    }

    @Override
    public void release(UUID orderId, UUID riderId) {
        execute(RELEASE, List.of(orderKey(orderId), riderKey(riderId)), riderId.toString());
    }

    @Override
    public void finish(UUID riderId) {
        execute(FINISH, List.of(riderKey(riderId)));
    }

    private Long execute(RedisScript<Long> script, List<String> keys, String... args) {
        try {
            return redisTemplate.execute(script, keys, (Object[]) args);
        } catch (DataAccessException e) {
            log.warn("[DISPATCH] Redis 실패 keys={} - {}", keys, e.getMessage());
            throw new BusinessException(DispatchErrorCode.DISPATCH_UNAVAILABLE);
        }
    }

    private static String orderKey(UUID orderId) {
        return ORDER_KEY.formatted(orderId);
    }

    private static String riderKey(UUID riderId) {
        return RIDER_ACTIVE_KEY.formatted(riderId);
    }
}
