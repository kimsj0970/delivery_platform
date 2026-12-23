package lib.messaging.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * 발행 결과를 outbox에 기록한다. 호출마다 짧은 트랜잭션 하나.
 */
@RequiredArgsConstructor
public class OutboxStatusUpdater {

    private final OutboxEventRepository outboxRepository;

    @Transactional
    public void markPublished(UUID outboxId) {
        outboxRepository.findById(outboxId).ifPresent(OutboxEvent::markPublished);
    }

    // 실패 횟수 +1, maxRetry에 닿으면 FAILED (더 이상 재발행하지 않고 사람이 확인)
    @Transactional
    public void markFailedAttempt(UUID outboxId, int maxRetry) {
        outboxRepository.findById(outboxId).ifPresent(event -> {
            event.increaseRetry(maxRetry);
            if (event.getStatus() == OutboxStatus.FAILED) {
                // 디스코드 알림 발송 자리 (재발행을 포기하고 FAILED가 된 시점)
            }
        });
    }
}
