package com.delivery.order.application.port;

import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;

import java.util.List;

/**
 * 주문 이벤트 발행 포트. 구현은 infrastructure/messaging (outbox에 저장 → 커밋 후 Kafka 발행).
 * 반드시 주문 저장과 같은 트랜잭션 안에서 호출한다.
 */
public interface OrderEventPort {

    void orderCreated(Order order, List<OrderItem> items);
}
