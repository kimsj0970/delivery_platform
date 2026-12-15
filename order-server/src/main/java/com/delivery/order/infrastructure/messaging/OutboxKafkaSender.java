package com.delivery.order.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

/**
 * outbox 한 건을 Kafka에 보낸다 (헤더 방식).
 *
 *   key:     orderId 등 (같은 key는 같은 파티션 → 순서 보장)
 *   headers: eventId, eventType   ← 컨슈머가 중복 거르기·종류 구분에 쓴다
 *   value:   payload JSON 그대로   ← outbox에 저장한 문자열을 다시 파싱하지 않고 그대로 싣는다
 */
@Component
@RequiredArgsConstructor
public class OutboxKafkaSender {

    public static final String HEADER_EVENT_ID = "eventId";
    public static final String HEADER_EVENT_TYPE = "eventType";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public CompletableFuture<SendResult<String, String>> send(OutboxMessage message) {
        // Kafka가 요구하는 전송 단위 (토픽, 키, 값, 헤더)
        ProducerRecord<String, String> record = new ProducerRecord<>(message.topic(), message.key(), message.payload());
        record.headers().add(HEADER_EVENT_ID, message.id().toString().getBytes(StandardCharsets.UTF_8));
        record.headers().add(HEADER_EVENT_TYPE, message.eventType().getBytes(StandardCharsets.UTF_8));

        return kafkaTemplate.send(record);
    }
}
