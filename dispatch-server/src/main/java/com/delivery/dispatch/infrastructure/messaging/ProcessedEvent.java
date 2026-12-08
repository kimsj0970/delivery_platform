package com.delivery.dispatch.infrastructure.messaging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 컨슈머 멱등 처리용.
 * 이벤트 처리와 같은 트랜잭션에서 저장한다.
 */
@Getter
@Entity
@Table(
        name = "p_processed_event",
        indexes = {
                @Index(name = "idx_processed_event_processed_at", columnList = "processed_at")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessedEvent {

    // 처리한 이벤트 ID (Kafka 메시지의 eventId). 같은 이벤트가 다시 오면 PK 중복으로 걸러진다
    @Id
    @Column(name = "event_id", columnDefinition = "BINARY(16)")
    private UUID eventId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "processed_at", nullable = false)
    private LocalDateTime processedAt;

    public static ProcessedEvent of(UUID eventId, String eventType) {
        ProcessedEvent event = new ProcessedEvent();
        event.eventId = eventId;
        event.eventType = eventType;
        event.processedAt = LocalDateTime.now();
        return event;
    }
}
