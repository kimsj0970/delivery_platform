package com.delivery.dispatch.infrastructure.messaging.payload;

import java.util.UUID;

/**
 * order.events의 OrderCreated에서 배차에 필요한 값만 받는다 (나머지 필드는 무시)
 */
public record OrderCreatedMessage(
        UUID orderId,
        UUID storeId,
        Double storeLatitude,
        Double storeLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude
) {
}
