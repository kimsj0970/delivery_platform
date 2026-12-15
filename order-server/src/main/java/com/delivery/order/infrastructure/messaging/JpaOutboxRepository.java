package com.delivery.order.infrastructure.messaging;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface JpaOutboxRepository extends JpaRepository<OutboxEvent, UUID> {

    // 재발행 대상: 아직 PENDING이고 일정 시간이 지난 것 (idx_outbox_status_created 인덱스를 탄다)
    List<OutboxEvent> findTop100ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(OutboxStatus status, LocalDateTime before);
}
