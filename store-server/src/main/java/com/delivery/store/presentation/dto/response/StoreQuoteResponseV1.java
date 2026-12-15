package com.delivery.store.presentation.dto.response;

import com.delivery.store.application.dto.result.StoreQuoteResultV1;
import com.delivery.store.domain.entity.StoreStatus;

import java.util.List;
import java.util.UUID;

public record StoreQuoteResponseV1(
        UUID storeId,
        StoreStatus status,
        Double latitude,
        Double longitude,
        List<MenuResponseV1> menus
) {
    public static StoreQuoteResponseV1 from(StoreQuoteResultV1 result) {
        return new StoreQuoteResponseV1(result.storeId(), result.status(), result.latitude(),
                result.longitude(),
                result.menus().stream().map(MenuResponseV1::from).toList());
    }
}
