package com.delivery.dispatch.presentation.dto.response;

import com.delivery.dispatch.application.dto.result.DispatchResultV1;
import com.delivery.dispatch.domain.entity.DispatchStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DispatchResponseV1(
        UUID orderId,
        UUID riderId,
        DispatchStatus status,
        LocalDateTime at
) {
    public static DispatchResponseV1 from(DispatchResultV1 result) {
        return new DispatchResponseV1(result.orderId(), result.riderId(), result.status(), result.at());
    }
}
