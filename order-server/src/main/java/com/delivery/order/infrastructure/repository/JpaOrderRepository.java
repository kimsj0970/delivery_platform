package com.delivery.order.infrastructure.repository;

import com.delivery.order.domain.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaOrderRepository extends JpaRepository<Order, UUID> {

    // uk_order_user_idempotency 인덱스를 탄다
    Optional<Order> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
}
