package com.delivery.store.application.dto.result;

import com.delivery.store.domain.entity.Menu;
import com.delivery.store.domain.entity.MenuStatus;

import java.util.UUID;

public record MenuResultV1(
        UUID id,
        String name,
        int price,
        MenuStatus status
) {
    public static MenuResultV1 from(Menu menu) {
        return new MenuResultV1(menu.getId(), menu.getName(), menu.getPrice(), menu.getStatus());
    }
}
