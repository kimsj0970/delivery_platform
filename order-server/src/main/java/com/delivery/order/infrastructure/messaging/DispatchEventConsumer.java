package com.delivery.order.infrastructure.messaging;

import com.delivery.order.application.service.OrderStatusServiceV1;
import com.delivery.order.infrastructure.messaging.payload.DispatchEventMessage;
import lib.messaging.EventHeaders;
import lib.messaging.consumer.NonRetryableEventException;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

/**
 * dispatch.events → 주문 상태 반영 (그룹 order-server)
 *
 *   헤더 확인 → payload 파싱 → OrderStatusServiceV1(중복 거르기 + 상태 변경, 한 트랜잭션) → 성공 시 ack
 *   예외가 나면 ack하지 않음 → 1초 간격 3번 재시도 → 그래도 실패하면 dispatch.events.DLT
 *   헤더 없음·파싱 실패는 다시 해도 실패하므로 바로 DLT
 */
@Component
@RequiredArgsConstructor
public class DispatchEventConsumer {

    private final OrderStatusServiceV1 orderStatusService;
    private final JsonMapper jsonMapper;

    @KafkaListener(topics = KafkaTopics.DISPATCH_EVENTS)
    public void consume(ConsumerRecord<String, String> record, Acknowledgment ack) {
        String eventId = EventHeaders.read(record, EventHeaders.EVENT_ID);
        String eventType = EventHeaders.read(record, EventHeaders.EVENT_TYPE);
        if (eventId == null || eventType == null) {
            throw new NonRetryableEventException("eventId·eventType 헤더 없음 offset=" + record.offset());
        }

        DispatchEventMessage message;
        try {
            message = jsonMapper.readValue(record.value(), DispatchEventMessage.class);
        } catch (JacksonException e) {
            throw new NonRetryableEventException("payload 파싱 실패 eventId=" + eventId, e);
        }

        orderStatusService.apply(UUID.fromString(eventId), eventType, message.orderId(), message.riderId());
        ack.acknowledge();
    }
}
