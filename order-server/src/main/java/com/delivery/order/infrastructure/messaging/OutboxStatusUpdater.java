package com.delivery.order.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 발행 결과를 outbox에 기록한다. 호출마다 짧은 트랜잭션 하나.
 */
@Component
@RequiredArgsConstructor
public class OutboxStatusUpdater {

    private final JpaOutboxRepository outboxRepository;

    @Transactional
    public void markPublished(UUID outboxId) {
        outboxRepository.findById(outboxId).ifPresent(OutboxEvent::markPublished);
    }

    // 실패 횟수 +1, maxRetry에 닿으면 FAILED (더 이상 재발행하지 않고 사람이 확인)
    @Transactional
    public void markFailedAttempt(UUID outboxId, int maxRetry) {
        outboxRepository.findById(outboxId).ifPresent(event -> event.increaseRetry(maxRetry));
    }
}
