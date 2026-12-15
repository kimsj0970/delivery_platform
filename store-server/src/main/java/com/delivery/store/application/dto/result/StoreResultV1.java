package com.delivery.store.application.dto.result;

import com.delivery.store.domain.entity.Store;
import com.delivery.store.domain.entity.StoreStatus;

import java.util.UUID;

public record StoreResultV1(
        UUID id,
        String name,
        String address,
        Double latitude,
        Double longitude,
        StoreStatus status
) {
    public static StoreResultV1 from(Store store) {
        return new StoreResultV1(store.getId(), store.getName(), store.getAddress(),
                store.getLatitude(), store.getLongitude(), store.getStatus());
    }
}
