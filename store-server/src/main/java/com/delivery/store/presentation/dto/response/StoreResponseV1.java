package com.delivery.store.presentation.dto.response;

import com.delivery.store.application.dto.result.StoreResultV1;
import com.delivery.store.domain.entity.StoreStatus;

import java.util.UUID;

public record StoreResponseV1(
        UUID id,
        String name,
        String address,
        Double latitude,
        Double longitude,
        StoreStatus status
) {
    public static StoreResponseV1 from(StoreResultV1 result) {
        return new StoreResponseV1(result.id(), result.name(), result.address(),
                result.latitude(), result.longitude(), result.status());
    }
}
