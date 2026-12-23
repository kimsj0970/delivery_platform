package com.delivery.dispatch.infrastructure.messaging;

import com.delivery.dispatch.application.dto.command.CreateDispatchCommandV1;
import com.delivery.dispatch.application.service.DispatchCreateServiceV1;
import com.delivery.dispatch.infrastructure.messaging.payload.OrderCreatedMessage;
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
 * order.events → 배차 생성 (그룹 dispatch-server)
 *
 *   OrderCreated만 처리하고, 다른 종류는 그냥 ack (나중에 order가 다른 이벤트를 추가해도 안전)
 *   성공 시 ack, 예외면 1초 간격 3번 재시도 후 order.events.DLT
 */
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final DispatchCreateServiceV1 dispatchCreateService;
    private final JsonMapper jsonMapper;

    @KafkaListener(topics = KafkaTopics.ORDER_EVENTS)
    public void consume(ConsumerRecord<String, String> record, Acknowledgment ack) {
        String eventId = EventHeaders.read(record, EventHeaders.EVENT_ID);
        String eventType = EventHeaders.read(record, EventHeaders.EVENT_TYPE);
        if (eventId == null || eventType == null) {
            throw new NonRetryableEventException("eventId·eventType 헤더 없음 offset=" + record.offset());
        }

        if (EventTypes.ORDER_CREATED.equals(eventType)) {
            OrderCreatedMessage message;
            try {
                message = jsonMapper.readValue(record.value(), OrderCreatedMessage.class);
            } catch (JacksonException e) {
                throw new NonRetryableEventException("payload 파싱 실패 eventId=" + eventId, e);
            }

            dispatchCreateService.createFromOrder(UUID.fromString(eventId), eventType,
                    new CreateDispatchCommandV1(message.orderId(), message.storeId(),
                            message.storeLatitude(), message.storeLongitude(),
                            message.deliveryLatitude(), message.deliveryLongitude()));
        }
        ack.acknowledge();
    }
}
