package lib.messaging.outbox;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.concurrent.Executor;

/**
 * 커밋 직후 바로 발행 (기획서 결정: "Outbox는 커밋 직후 바로 발행, 실패분만 스케줄러가 재발행")
 *
 *   업무 트랜잭션 커밋 ─▶ OutboxSavedEvent ─▶ (outboxExecutor 스레드) Kafka 전송
 *        성공 → PUBLISHED
 *        실패 → PENDING 유지 + retry_count +1 → OutboxRelayScheduler가 다시 보냄
 *
 * @Async: Kafka가 느리거나 죽어 있어도 API 응답이 기다리지 않게 한다
 */
@Slf4j
public class OutboxPublisher {

    private final OutboxKafkaSender sender;
    private final OutboxStatusUpdater statusUpdater;
    private final Executor outboxExecutor;
    private final int maxRetry;

    public OutboxPublisher(OutboxKafkaSender sender, OutboxStatusUpdater statusUpdater,
                           Executor outboxExecutor, int maxRetry) {
        this.sender = sender;
        this.statusUpdater = statusUpdater;
        this.outboxExecutor = outboxExecutor;
        this.maxRetry = maxRetry;
    }

    @Async("outboxExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOutboxSaved(OutboxSavedEvent event) {
        OutboxMessage message = event.message();
        try {
            sender.send(message)
                    // 결과 처리(DB 갱신)를 Kafka 프로듀서 스레드에서 하지 않도록 outboxExecutor로 넘긴다
                    .whenCompleteAsync((result, ex) -> {
                        if (ex == null) {
                            statusUpdater.markPublished(message.id());
                        } else {
                            log.warn("[OUTBOX] 즉시 발행 실패, 스케줄러가 재발행 id={} type={} - {}", message.id(), message.eventType(), ex.getMessage());
                            statusUpdater.markFailedAttempt(message.id(), maxRetry);
                        }
                    }, outboxExecutor);
        } catch (Exception e) {
            // 직렬화 실패, Kafka 메타데이터 대기 초과 등 send() 자체가 던진 예외
            log.warn("[OUTBOX] 즉시 발행 실패, 스케줄러가 재발행 id={} type={} - {}", message.id(), message.eventType(), e.getMessage());
            statusUpdater.markFailedAttempt(message.id(), maxRetry);
        }
    }
}
