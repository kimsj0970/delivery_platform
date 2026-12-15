package com.delivery.order.application.dto.result;

import com.delivery.order.domain.entity.OrderItem;

import java.util.UUID;

public record OrderItemResultV1(
        UUID menuId,
        String menuName,
        int unitPrice,
        int quantity
) {
    public static OrderItemResultV1 from(OrderItem item) {
        return new OrderItemResultV1(item.getMenuId(), item.getMenuName(), item.getUnitPrice(), item.getQuantity());
    }
}
