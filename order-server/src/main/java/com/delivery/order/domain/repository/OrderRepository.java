package com.delivery.order.domain.repository;

import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;
import com.delivery.order.domain.entity.OrderStatus;

import java.util.Collection;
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

    // 조건부 상태 변경: 현재 상태가 from 중 하나일 때만 to로. 바뀐 행 수(0 또는 1)를 돌려준다
    int changeStatus(UUID orderId, Collection<OrderStatus> from, OrderStatus to);

    // 라이더 배정: 현재 상태가 from 중 하나일 때만 RIDER_ASSIGNED + riderId
    int assignRider(UUID orderId, UUID riderId, Collection<OrderStatus> from);
}
