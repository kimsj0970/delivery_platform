package com.delivery.order.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 즉시 발행에 실패했거나(Kafka 장애), 발행 직전에 서버가 죽어 PENDING으로 남은 outbox를 다시 보낸다.
 *
 * - 만든 지 grace 시간(기본 5초)이 지난 PENDING만 본다: 즉시 발행이 진행 중인 건과 겹치지 않게
 * - order 인스턴스가 여러 대면 같은 건을 두 번 보낼 수 있다 → 컨슈머가 eventId로 중복을 거르므로 괜찮다
 */
@Slf4j
@Component
public class OutboxRelayScheduler {

    private final JpaOutboxRepository outboxRepository;
    private final OutboxKafkaSender sender;
    private final OutboxStatusUpdater statusUpdater;
    private final long graceMs;
    private final int maxRetry;

    public OutboxRelayScheduler(JpaOutboxRepository outboxRepository,
                                OutboxKafkaSender sender,
                                OutboxStatusUpdater statusUpdater,
                                @Value("${custom.outbox.relay-grace-ms:5000}") long graceMs,
                                @Value("${custom.outbox.max-retry:10}") int maxRetry) {
        this.outboxRepository = outboxRepository;
        this.sender = sender;
        this.statusUpdater = statusUpdater;
        this.graceMs = graceMs;
        this.maxRetry = maxRetry;
    }

    @Scheduled(fixedDelayString = "${custom.outbox.relay-interval-ms:5000}")
    public void relay() {
        LocalDateTime before = LocalDateTime.now().minusNanos(graceMs * 1_000_000);
        List<OutboxEvent> pending = outboxRepository
                .findTop100ByStatusAndCreatedAtBeforeOrderByCreatedAtAsc(OutboxStatus.PENDING, before);

        if (pending.isEmpty()) {
            return;
        }
        log.info("[OUTBOX] 재발행 대상 {}건", pending.size());

        for (OutboxEvent event : pending) {
            try {
                sender.send(OutboxMessage.from(event)).get(3, TimeUnit.SECONDS);
                statusUpdater.markPublished(event.getId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                log.warn("[OUTBOX] 재발행 실패 id={} retry={} - {}", event.getId(), event.getRetryCount() + 1, e.getMessage());
                statusUpdater.markFailedAttempt(event.getId(), maxRetry);
            }
        }
    }
}
