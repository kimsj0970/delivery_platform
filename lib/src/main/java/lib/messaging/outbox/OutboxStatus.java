package lib.messaging.outbox;

// outbox 발행 상태
public enum OutboxStatus {
    PENDING, PUBLISHED, FAILED
}
