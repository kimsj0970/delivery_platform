package com.delivery.dispatch.domain.repository;

import com.delivery.dispatch.domain.entity.Dispatch;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 도메인이 쓰는 배차 저장소 포트. 구현은 infrastructure의 어댑터.
 * 상태 전이는 모두 조건부 UPDATE: 바뀐 행 수(0 또는 1)로 성공 여부를 판단한다.
 */
public interface DispatchRepository {

    Dispatch save(Dispatch dispatch);

    Optional<Dispatch> findByOrderId(UUID orderId);

    // OFFERING → ASSIGNED (수락 경쟁의 최종 확정)
    int assign(UUID orderId, UUID riderId, LocalDateTime now);

    // ASSIGNED → PICKED_UP (배정된 라이더 본인만)
    int pickUp(UUID orderId, UUID riderId, LocalDateTime now);

    // PICKED_UP → DELIVERED (배정된 라이더 본인만)
    int deliver(UUID orderId, UUID riderId, LocalDateTime now);

    // 열린 콜: OFFERING을 요청 순으로 (idx_dispatch_status_requested)
    List<Dispatch> findOpen(int size);
}
