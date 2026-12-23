package com.delivery.dispatch.application.dto.command;

import java.util.UUID;

// OrderCreated에서 배차 생성에 필요한 값만
public record CreateDispatchCommandV1(
        UUID orderId,
        UUID storeId,
        Double storeLatitude,
        Double storeLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude
) {
}
