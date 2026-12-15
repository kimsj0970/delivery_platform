package com.delivery.order.application.dto.result;

import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;
import com.delivery.order.domain.entity.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResultV1(
        UUID id,
        UUID storeId,
        OrderStatus status,
        int menuAmount,
        int deliveryFee,
        int totalAmount,
        List<OrderItemResultV1> items,
        LocalDateTime createdAt
) {
    public static OrderResultV1 of(Order order, List<OrderItem> items) {
        return new OrderResultV1(order.getId(), order.getStoreId(), order.getStatus(),
                order.getMenuAmount(), order.getDeliveryFee(), order.getTotalAmount(),
                items.stream().map(OrderItemResultV1::from).toList(),
                order.getCreatedAt());
    }
}
