package com.delivery.order.infrastructure.repository;

import com.delivery.order.domain.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaOrderItemRepository extends JpaRepository<OrderItem, UUID> {

    // idx_order_item_order 인덱스를 탄다
    List<OrderItem> findAllByOrderId(UUID orderId);
}
