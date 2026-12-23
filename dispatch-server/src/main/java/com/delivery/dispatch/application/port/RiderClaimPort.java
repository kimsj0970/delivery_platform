package com.delivery.dispatch.application.port;

import java.util.UUID;

/**
 * 콜 선점 판정 포트 (구현: Redis Lua). DB에 닿기 전에 경쟁을 메모리에서 끝낸다.
 */
public interface RiderClaimPort {

    // 수락 판정: 승리하면 배정 표시 + 라이더 진행 건수 +1
    ClaimResult claim(UUID orderId, UUID riderId);

    // DB 확정에 실패했을 때 되돌리기: 배정 표시가 이 라이더면 지우고 진행 건수 -1
    void release(UUID orderId, UUID riderId);

    // 배달 완료: 라이더 진행 건수 -1 (배정 표시는 TTL로 사라진다)
    void finish(UUID riderId);

    enum ClaimResult {
        WON,              // 1
        ALREADY_ASSIGNED, // 0
        LIMIT_EXCEEDED,   // -1
        CANCELLED         // -3
    }
}
