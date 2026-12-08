package com.delivery.order.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lib.entity.BaseEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

/**
 * 주문. 상태 전이는 UPDATE ... WHERE id = ? AND status = ? 조건부 변경으로만 한다.
 */
@Getter
// ORDER는 JPQL 예약어라 엔티티 이름을 Orders로 둔다 (JPQL: select o from Orders o)
@Entity(name = "Orders")
@Table(
        name = "p_order",
        indexes = {
                @Index(name = "idx_order_user_created", columnList = "user_id, created_at"),
                @Index(name = "idx_order_status", columnList = "status")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_order_user_idempotency", columnNames = {"user_id", "idempotency_key"})
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "user_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID userId;

    @Column(name = "store_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID storeId;

    // 배정된 라이더 (배정 전에는 null)
    @Column(name = "rider_id", columnDefinition = "BINARY(16)")
    private UUID riderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20)")
    private OrderStatus status;

    // 메뉴 합계, 배달비, 최종 금액 (결제 단계 없음: 주문 생성 = 결제 완료로 간주)
    @Column(name = "menu_amount", nullable = false)
    private int menuAmount;

    @Column(name = "delivery_fee", nullable = false)
    private int deliveryFee;

    @Column(name = "total_amount", nullable = false)
    private int totalAmount;

    // 주문 시점의 가게 위치 (store quote 결과 스냅샷)
    @Column(name = "store_latitude", nullable = false)
    private Double storeLatitude;

    @Column(name = "store_longitude", nullable = false)
    private Double storeLongitude;

    // 배달받을 위치
    @Column(name = "delivery_latitude", nullable = false)
    private Double deliveryLatitude;

    @Column(name = "delivery_longitude", nullable = false)
    private Double deliveryLongitude;

    // 같은 요청이 두 번 와도 주문은 하나만 생기게 하는 키 (Idempotency-Key 헤더)
    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;

    public static Order create(UUID userId, UUID storeId, int menuAmount, int deliveryFee,
                               Double storeLatitude, Double storeLongitude,
                               Double deliveryLatitude, Double deliveryLongitude,
                               String idempotencyKey) {
        Order order = new Order();
        order.userId = userId;
        order.storeId = storeId;
        order.status = OrderStatus.CREATED;
        order.menuAmount = menuAmount;
        order.deliveryFee = deliveryFee;
        order.totalAmount = menuAmount + deliveryFee;
        order.storeLatitude = storeLatitude;
        order.storeLongitude = storeLongitude;
        order.deliveryLatitude = deliveryLatitude;
        order.deliveryLongitude = deliveryLongitude;
        order.idempotencyKey = idempotencyKey;
        return order;
    }
}
