package com.delivery.order.infrastructure.messaging;

import java.util.UUID;

/**
 * 발행에 필요한 outbox 내용 스냅샷 (커밋 후 다시 DB를 읽지 않고 바로 보내기 위해)
 */
public record OutboxMessage(
        UUID id,
        String topic,
        String key,
        String eventType,
        String payload // 페이로드(payload)는 메시지에서 실제로 전달하려는 내용물
) {
    public static OutboxMessage from(OutboxEvent event) {
        return new OutboxMessage(event.getId(), event.getTopic(), event.getEventKey(),
                event.getEventType(), event.getPayload());
    }
}
