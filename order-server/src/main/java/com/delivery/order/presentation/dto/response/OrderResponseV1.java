package com.delivery.order.presentation.dto.response;

import com.delivery.order.application.dto.result.OrderItemResultV1;
import com.delivery.order.application.dto.result.OrderResultV1;
import com.delivery.order.domain.entity.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponseV1(
        UUID id,
        UUID storeId,
        OrderStatus status,
        int menuAmount,
        int deliveryFee,
        int totalAmount,
        List<Item> items,
        LocalDateTime createdAt
) {
    public record Item(UUID menuId, String menuName, int unitPrice, int quantity) {
        static Item from(OrderItemResultV1 result) {
            return new Item(result.menuId(), result.menuName(), result.unitPrice(), result.quantity());
        }
    }

    public static OrderResponseV1 from(OrderResultV1 result) {
        return new OrderResponseV1(result.id(), result.storeId(), result.status(),
                result.menuAmount(), result.deliveryFee(), result.totalAmount(),
                result.items().stream().map(Item::from).toList(),
                result.createdAt());
    }
}
