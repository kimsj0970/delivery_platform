package com.delivery.dispatch.infrastructure.repository;

import com.delivery.dispatch.domain.entity.Dispatch;
import com.delivery.dispatch.domain.entity.DispatchStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * @Modifying 쿼리는 Auditing이 updated_at을 채우지 않으므로 직접 넣는다.
 */
public interface JpaDispatchRepository extends JpaRepository<Dispatch, UUID> {

    // uk_dispatch_order 인덱스를 탄다
    Optional<Dispatch> findByOrderId(UUID orderId);

    // idx_dispatch_status_requested 인덱스를 탄다
    List<Dispatch> findByStatusOrderByRequestedAtAsc(DispatchStatus status, Pageable pageable);

    // 수락 확정: OFFERING일 때만 (취소·다른 라이더 배정과 경쟁)
    @Modifying
    @Query("update Dispatch d set d.status = :to, d.riderId = :riderId, d.assignedAt = :now, d.updatedAt = :now "
            + "where d.orderId = :orderId and d.status = :from")
    int assign(@Param("orderId") UUID orderId, @Param("riderId") UUID riderId,
               @Param("from") DispatchStatus from, @Param("to") DispatchStatus to, @Param("now") LocalDateTime now);

    @Modifying
    @Query("update Dispatch d set d.status = :to, d.pickedUpAt = :now, d.updatedAt = :now "
            + "where d.orderId = :orderId and d.riderId = :riderId and d.status = :from")
    int pickUp(@Param("orderId") UUID orderId, @Param("riderId") UUID riderId,
               @Param("from") DispatchStatus from, @Param("to") DispatchStatus to, @Param("now") LocalDateTime now);

    @Modifying
    @Query("update Dispatch d set d.status = :to, d.deliveredAt = :now, d.updatedAt = :now "
            + "where d.orderId = :orderId and d.riderId = :riderId and d.status = :from")
    int deliver(@Param("orderId") UUID orderId, @Param("riderId") UUID riderId,
                @Param("from") DispatchStatus from, @Param("to") DispatchStatus to, @Param("now") LocalDateTime now);
}
