package com.delivery.dispatch.infrastructure.messaging.payload;

import com.delivery.dispatch.domain.entity.Dispatch;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * CallOffered: 라이더 전원에게 열린 콜 정보
 */
public record CallOfferedPayload(
        UUID dispatchId,
        UUID orderId,
        UUID storeId,
        Double storeLatitude,
        Double storeLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        LocalDateTime requestedAt
) {
    public static CallOfferedPayload from(Dispatch dispatch) {
        return new CallOfferedPayload(dispatch.getId(), dispatch.getOrderId(), dispatch.getStoreId(),
                dispatch.getStoreLatitude(), dispatch.getStoreLongitude(),
                dispatch.getDeliveryLatitude(), dispatch.getDeliveryLongitude(),
                dispatch.getRequestedAt());
    }
}
