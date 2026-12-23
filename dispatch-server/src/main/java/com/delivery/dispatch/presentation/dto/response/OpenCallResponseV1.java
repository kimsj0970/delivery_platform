package com.delivery.dispatch.presentation.dto.response;

import com.delivery.dispatch.application.dto.result.OpenCallResultV1;

import java.time.LocalDateTime;
import java.util.UUID;

public record OpenCallResponseV1(
        UUID orderId,
        UUID storeId,
        Double storeLatitude,
        Double storeLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        LocalDateTime requestedAt
) {
    public static OpenCallResponseV1 from(OpenCallResultV1 result) {
        return new OpenCallResponseV1(result.orderId(), result.storeId(),
                result.storeLatitude(), result.storeLongitude(),
                result.deliveryLatitude(), result.deliveryLongitude(),
                result.requestedAt());
    }
}
