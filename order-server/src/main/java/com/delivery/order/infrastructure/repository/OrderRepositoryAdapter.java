package com.delivery.order.infrastructure.repository;

import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;
import com.delivery.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;
    private final JpaOrderItemRepository jpaOrderItemRepository;

    @Override
    public Order save(Order order) {
        // 바로 flush해서 Idempotency-Key 유니크 위반을 이 시점에 터뜨린다
        return jpaOrderRepository.saveAndFlush(order);
    }

    @Override
    public List<OrderItem> saveItems(List<OrderItem> items) {
        return jpaOrderItemRepository.saveAll(items);
    }

    @Override
    public Optional<Order> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey) {
        return jpaOrderRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
    }

    @Override
    public List<OrderItem> findItemsByOrderId(UUID orderId) {
        return jpaOrderItemRepository.findAllByOrderId(orderId);
    }
}
