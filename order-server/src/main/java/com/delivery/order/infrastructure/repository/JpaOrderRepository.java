package com.delivery.order.infrastructure.repository;

import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface JpaOrderRepository extends JpaRepository<Order, UUID> {

    // uk_order_user_idempotency 인덱스를 탄다
    Optional<Order> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);

    // 조건부 상태 변경 (@Modifying은 Auditing이 안 채우므로 updated_at을 직접 넣는다)
    @Modifying
    @Query("update Orders o set o.status = :to, o.updatedAt = :now where o.id = :id and o.status in :from")
    int changeStatus(@Param("id") UUID id, @Param("from") Collection<OrderStatus> from,
                     @Param("to") OrderStatus to, @Param("now") LocalDateTime now);

    @Modifying
    @Query("update Orders o set o.status = :to, o.riderId = :riderId, o.updatedAt = :now "
            + "where o.id = :id and o.status in :from")
    int assignRider(@Param("id") UUID id, @Param("riderId") UUID riderId, @Param("from") Collection<OrderStatus> from,
                    @Param("to") OrderStatus to, @Param("now") LocalDateTime now);
}
