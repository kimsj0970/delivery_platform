package com.delivery.order.infrastructure.messaging;

/**
 * outbox 저장을 알리는 스프링 내부 이벤트. 트랜잭션이 커밋된 뒤에만 OutboxPublisher가 받는다.
 */
public record OutboxSavedEvent(OutboxMessage message) {
}
