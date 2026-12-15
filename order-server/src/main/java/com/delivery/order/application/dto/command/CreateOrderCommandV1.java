package com.delivery.order.application.dto.command;

import java.util.List;
import java.util.UUID;

public record CreateOrderCommandV1(
        UUID storeId,
        List<Item> items,
        String idempotencyKey
) {
    public record Item(UUID menuId, int quantity) {
    }
}
