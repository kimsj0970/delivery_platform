package com.delivery.order.infrastructure.client.dto;

import java.util.List;
import java.util.UUID;

/**
 * store의 StoreQuoteResponseV1과 같은 모양. 상태 값은 store enum에 묶이지 않도록 문자열로 받는다.
 */
public record StoreQuoteResponse(
        UUID storeId,
        String status,
        List<Menu> menus
) {
    public record Menu(UUID id, String name, int price, String status) {
    }
}
