package com.delivery.order.domain.repository;

import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 도메인이 쓰는 주문 저장소 포트. 구현은 infrastructure의 어댑터.
 */
public interface OrderRepository {

    // 바로 flush한다: (user_id, idempotency_key) 유니크 위반을 저장 시점에 바로 알 수 있게
    Order save(Order order);

    List<OrderItem> saveItems(List<OrderItem> items);

    Optional<Order> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);

    List<OrderItem> findItemsByOrderId(UUID orderId);
}
