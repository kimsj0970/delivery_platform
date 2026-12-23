package com.delivery.dispatch.application.dto.result;

import com.delivery.dispatch.domain.entity.DispatchStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DispatchResultV1(
        UUID orderId,
        UUID riderId,
        DispatchStatus status,
        LocalDateTime at
) {
}
