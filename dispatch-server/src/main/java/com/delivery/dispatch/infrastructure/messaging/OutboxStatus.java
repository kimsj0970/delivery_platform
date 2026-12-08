package com.delivery.dispatch.infrastructure.messaging;

// outbox 발행 상태
public enum OutboxStatus {
    PENDING, PUBLISHED, FAILED
}
