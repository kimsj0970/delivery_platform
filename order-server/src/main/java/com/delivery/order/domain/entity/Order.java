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
import java.util.concurrent.ThreadLocalRandom;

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

    // 픽업 위치 (생성 시 임의 좌표)
    @Column(name = "store_latitude", nullable = false)
    private Double storeLatitude;

    @Column(name = "store_longitude", nullable = false)
    private Double storeLongitude;

    // 배달 위치 (생성 시 임의 좌표)
    @Column(name = "delivery_latitude", nullable = false)
    private Double deliveryLatitude;

    @Column(name = "delivery_longitude", nullable = false)
    private Double deliveryLongitude;

    // 같은 요청이 두 번 와도 주문은 하나만 생기게 하는 키 (Idempotency-Key 헤더)
    @Column(name = "idempotency_key", nullable = false, length = 64)
    private String idempotencyKey;

    // 픽업(가게)·배달 위치: 배차 대상 선정에 쓰지 않으므로 강남역 근처 임의 좌표로 넣는다 (약 ±1km)
    private static final double BASE_LATITUDE = 37.4979;
    private static final double BASE_LONGITUDE = 127.0276;
    private static final double LOCATION_RANGE = 0.01;

    public static Order create(UUID userId, UUID storeId, int menuAmount, String idempotencyKey) {
        Order order = new Order();
        order.userId = userId;
        order.storeId = storeId;
        order.status = OrderStatus.CREATED;
        order.menuAmount = menuAmount;
        order.deliveryFee = 3000; // 배달비 고정
        order.totalAmount = menuAmount + 3000;
        order.storeLatitude = randomAround(BASE_LATITUDE);
        order.storeLongitude = randomAround(BASE_LONGITUDE);
        order.deliveryLatitude = randomAround(BASE_LATITUDE);
        order.deliveryLongitude = randomAround(BASE_LONGITUDE);
        order.idempotencyKey = idempotencyKey;
        return order;
    }

    private static double randomAround(double base) {
        return base + ThreadLocalRandom.current().nextDouble(-LOCATION_RANGE, LOCATION_RANGE);
    }
}
