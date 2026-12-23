package com.delivery.dispatch.application.port;

import com.delivery.dispatch.domain.entity.Dispatch;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 배차 이벤트 발행 포트 (구현: outbox → dispatch.events). 반드시 업무 트랜잭션 안에서 호출한다.
 */
public interface DispatchEventPort {

    // 배차 생성 → 라이더 전원에게 콜 (order가 받아 DISPATCHING으로 바꾼다. 콜 알림 서버는 범위에서 뺌)
    void callOffered(Dispatch dispatch);

    void riderAssigned(UUID orderId, UUID riderId, LocalDateTime at);

    void pickedUp(UUID orderId, UUID riderId, LocalDateTime at);

    void delivered(UUID orderId, UUID riderId, LocalDateTime at);
}
