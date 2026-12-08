package com.delivery.dispatch.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lib.entity.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 배차 OR 주문
 * 수락과 사용자 취소는 WHERE status = 'OFFERING' 조건부 UPDATE로 경쟁한다.
 */
@Getter
@Entity
@Table(
        name = "p_dispatch",
        indexes = {
                @Index(name = "idx_dispatch_status_requested", columnList = "status, requested_at"),
                @Index(name = "idx_dispatch_rider_status", columnList = "rider_id, status")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_dispatch_order", columnNames = {"order_id"})
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Dispatch extends BaseTimeEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "order_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID orderId;

    @Column(name = "store_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID storeId;

    // 픽업 위치 (가게)와 배달 위치
    @Column(name = "store_latitude", nullable = false)
    private Double storeLatitude;

    @Column(name = "store_longitude", nullable = false)
    private Double storeLongitude;

    @Column(name = "delivery_latitude", nullable = false)
    private Double deliveryLatitude;

    @Column(name = "delivery_longitude", nullable = false)
    private Double deliveryLongitude;

    // 배정된 라이더 (배정 전에는 null)
    @Column(name = "rider_id", columnDefinition = "BINARY(16)")
    private UUID riderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20)")
    private DispatchStatus status;

    // 배차 요청 시각. 열린 콜 목록(status = OFFERING)을 요청 순으로 보여줄 때 쓴다
    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    // 배달 기사 배정 시간
    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    // 배달 기사의 음식 픽업 시간
    @Column(name = "picked_up_at")
    private LocalDateTime pickedUpAt;

    // 고객에게 배달이 완료된 시간
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    public static Dispatch create(UUID orderId, UUID storeId,
                                  Double storeLatitude, Double storeLongitude,
                                  Double deliveryLatitude, Double deliveryLongitude) {
        Dispatch dispatch = new Dispatch();
        dispatch.orderId = orderId;
        dispatch.storeId = storeId;
        dispatch.storeLatitude = storeLatitude;
        dispatch.storeLongitude = storeLongitude;
        dispatch.deliveryLatitude = deliveryLatitude;
        dispatch.deliveryLongitude = deliveryLongitude;
        dispatch.status = DispatchStatus.OFFERING;
        dispatch.requestedAt = LocalDateTime.now();
        return dispatch;
    }
}
