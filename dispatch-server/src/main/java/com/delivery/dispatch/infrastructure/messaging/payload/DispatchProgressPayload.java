package com.delivery.dispatch.infrastructure.messaging.payload;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * RiderAssigned · PickedUp · Delivered 공통 내용
 */
public record DispatchProgressPayload(
        UUID orderId,
        UUID riderId,
        LocalDateTime at
) {
}
