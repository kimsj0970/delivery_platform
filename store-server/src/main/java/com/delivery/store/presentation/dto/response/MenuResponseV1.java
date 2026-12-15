package com.delivery.store.presentation.dto.response;

import com.delivery.store.application.dto.result.MenuResultV1;
import com.delivery.store.domain.entity.MenuStatus;

import java.util.UUID;

public record MenuResponseV1(
        UUID id,
        String name,
        int price,
        MenuStatus status
) {
    public static MenuResponseV1 from(MenuResultV1 result) {
        return new MenuResponseV1(result.id(), result.name(), result.price(), result.status());
    }
}
