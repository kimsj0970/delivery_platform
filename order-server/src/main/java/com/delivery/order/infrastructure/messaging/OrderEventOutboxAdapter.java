package com.delivery.order.infrastructure.messaging;

import com.delivery.order.application.port.OrderEventPort;
import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;
import com.delivery.order.infrastructure.messaging.payload.OrderCreatedPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

/**
 * 주문 이벤트를 outbox 테이블에 저장한다 (주문과 같은 트랜잭션).
 * Kafka로 바로 보내지 않는 이유: DB 커밋과 Kafka 전송은 한 트랜잭션으로 묶을 수 없어서,
 * "주문은 저장됐는데 이벤트는 안 나감" 또는 그 반대가 생길 수 있기 때문이다.
 * 커밋이 끝나면 OutboxPublisher가 바로 보내고, 실패한 것은 OutboxRelayScheduler가 다시 보낸다.
 */
@Component
@RequiredArgsConstructor
public class OrderEventOutboxAdapter implements OrderEventPort {

    private final JpaOutboxRepository outboxRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final JsonMapper jsonMapper;

    @Override
    public void orderCreated(Order order, List<OrderItem> items) {
        save(KafkaTopics.ORDER_EVENTS, order.getId().toString(), OrderEventTypes.ORDER_CREATED,
                OrderCreatedPayload.of(order, items));
    }

    private void save(String topic, String key, String eventType, Object payload) {
        OutboxEvent outbox = outboxRepository.save(OutboxEvent.create(topic, key, eventType, jsonMapper.writeValueAsString(payload)));

        // 커밋 후 발행 신호 (롤백되면 OutboxPublisher에 전달되지 않는다)
        applicationEventPublisher.publishEvent(new OutboxSavedEvent(OutboxMessage.from(outbox)));
    }
}
