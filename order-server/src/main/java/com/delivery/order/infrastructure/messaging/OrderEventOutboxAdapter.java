package com.delivery.order.infrastructure.messaging;

import com.delivery.order.application.port.OrderEventPort;
import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;
import com.delivery.order.infrastructure.messaging.payload.OrderCreatedPayload;
import lib.messaging.outbox.OutboxAppender;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 주문 이벤트를 outbox에 저장한다 (주문과 같은 트랜잭션).
 * 저장·커밋 후 발행·재발행은 lib의 outbox(OutboxAppender → OutboxPublisher → OutboxRelayScheduler)가 맡는다.
 */
@Component
@RequiredArgsConstructor
public class OrderEventOutboxAdapter implements OrderEventPort {

    private final OutboxAppender outboxAppender;

    @Override
    public void orderCreated(Order order, List<OrderItem> items) {
        outboxAppender.append(KafkaTopics.ORDER_EVENTS, order.getId().toString(),
                OrderEventTypes.ORDER_CREATED, OrderCreatedPayload.of(order, items));
    }
}
