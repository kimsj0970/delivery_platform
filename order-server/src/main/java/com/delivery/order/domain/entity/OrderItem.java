package com.delivery.order.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lib.entity.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

/**
 * 주문 항목. 메뉴 정보는 주문 시점 값을 복사해 둔다 (store DB를 조회하지 않음).
 */
@Getter
@Entity
@Table(
        name = "p_order_item",
        indexes = {
                @Index(name = "idx_order_item_order", columnList = "order_id")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem extends BaseTimeEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "order_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID orderId;

    @Column(name = "menu_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID menuId;

    // 주문 시점의 메뉴 이름·가격 스냅샷
    @Column(name = "menu_name", nullable = false, length = 100)
    private String menuName;

    @Column(name = "unit_price", nullable = false)
    private int unitPrice;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    public static OrderItem create(UUID orderId, UUID menuId, String menuName, int unitPrice, int quantity) {
        OrderItem item = new OrderItem();
        item.orderId = orderId;
        item.menuId = menuId;
        item.menuName = menuName;
        item.unitPrice = unitPrice;
        item.quantity = quantity;
        return item;
    }
}
