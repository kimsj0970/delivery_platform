package com.delivery.dispatch.application.dto.result;

import com.delivery.dispatch.domain.entity.Dispatch;

import java.time.LocalDateTime;
import java.util.UUID;

public record OpenCallResultV1(
        UUID orderId,
        UUID storeId,
        Double storeLatitude,
        Double storeLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        LocalDateTime requestedAt
) {
    public static OpenCallResultV1 from(Dispatch dispatch) {
        return new OpenCallResultV1(dispatch.getOrderId(), dispatch.getStoreId(),
                dispatch.getStoreLatitude(), dispatch.getStoreLongitude(),
                dispatch.getDeliveryLatitude(), dispatch.getDeliveryLongitude(),
                dispatch.getRequestedAt());
    }
}
