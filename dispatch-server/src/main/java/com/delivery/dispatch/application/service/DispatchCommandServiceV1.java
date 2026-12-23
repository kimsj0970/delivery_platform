package com.delivery.dispatch.application.service;

import com.delivery.dispatch.application.dto.result.DispatchResultV1;
import com.delivery.dispatch.application.port.RiderClaimPort;
import com.delivery.dispatch.application.port.RiderClaimPort.ClaimResult;
import com.delivery.dispatch.domain.exception.DispatchErrorCode;
import lib.util.SecurityUtils;
import lib.web.error.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 라이더의 배차 행동 (수락·픽업·완료)
 *
 * 수락 흐름 (낙관적·비관적 락 대신 Redis Lua + DB 조건부 UPDATE, README "동시성 제어 방식")
 *   ① Redis 수락 Lua: 이미 배정? 취소됨? 라이더 한도 초과? → 아니면 배정 표시 + 건수 +1 (원자적)
 *      → 수천 명이 몰려도 여기서 1명만 통과, 나머지는 DB에 닿지 않고 409
 *   ② 승자만 DB: UPDATE ... WHERE status = 'OFFERING' + outbox(RiderAssigned) 한 트랜잭션
 *   ③ ②가 실패하면(드묾: Redis 데이터 유실, 배차가 아직 안 만들어짐 등) 정리 Lua로 ①을 되돌린다
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchCommandServiceV1 {

    private final RiderClaimPort riderClaimPort;
    private final DispatchWriterV1 dispatchWriter;

    public DispatchResultV1 accept(UUID orderId) {
        UUID riderId = SecurityUtils.getCurrentUserId();

        // ① Redis 판정
        ClaimResult result = riderClaimPort.claim(orderId, riderId);
        switch (result) {
            case ALREADY_ASSIGNED -> throw new BusinessException(DispatchErrorCode.ALREADY_ASSIGNED);
            case LIMIT_EXCEEDED -> throw new BusinessException(DispatchErrorCode.RIDER_LIMIT_EXCEEDED);
            case CANCELLED -> throw new BusinessException(DispatchErrorCode.ORDER_CANCELLED);
            case WON -> { }
        }

        // ② DB 확정, ③ 실패 시 되돌리기
        try {
            return dispatchWriter.assign(orderId, riderId);
        } catch (RuntimeException e) {
            releaseQuietly(orderId, riderId);
            throw e;
        }
    }

    public DispatchResultV1 pickUp(UUID orderId) {
        return dispatchWriter.pickUp(orderId, SecurityUtils.getCurrentUserId());
    }

    public DispatchResultV1 complete(UUID orderId) {
        UUID riderId = SecurityUtils.getCurrentUserId();
        DispatchResultV1 result = dispatchWriter.deliver(orderId, riderId);

        // 완료는 DB 기준으로 이미 확정. Redis 건수 감소가 실패해도 응답은 성공 (복구 배치가 DB 기준으로 맞춘다)
        try {
            riderClaimPort.finish(riderId);
        } catch (RuntimeException e) {
            log.warn("[DISPATCH] 라이더 진행 건수 감소 실패 riderId={} - {}", riderId, e.getMessage());
        }
        return result;
    }

    private void releaseQuietly(UUID orderId, UUID riderId) {
        try {
            riderClaimPort.release(orderId, riderId);
        } catch (RuntimeException e) {
            log.warn("[DISPATCH] 배정 표시 되돌리기 실패 orderId={} riderId={} - {}", orderId, riderId, e.getMessage());
        }
    }
}
