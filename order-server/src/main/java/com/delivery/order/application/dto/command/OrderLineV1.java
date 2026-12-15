package com.delivery.order.application.dto.command;

import java.util.UUID;

/**
 * store에서 확인한 가격·이름으로 확정된 주문 한 줄 (아직 주문 ID가 없는 상태)
 */
public record OrderLineV1(
        UUID menuId,
        String menuName,
        int unitPrice,
        int quantity
) {
    public int amount() {
        return unitPrice * quantity;
    }
}
