package com.delivery.order.infrastructure.messaging.payload;

import java.util.UUID;

/**
 * dispatch.events 메시지에서 order가 쓰는 값만 받는다 (나머지 필드는 무시).
 * riderId는 RiderAssigned 이후 이벤트에만 있다.
 */
public record DispatchEventMessage(
        UUID orderId,
        UUID riderId
) {
}
