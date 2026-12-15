package com.delivery.store.application.dto.result;

import com.delivery.store.domain.entity.Menu;
import com.delivery.store.domain.entity.Store;
import com.delivery.store.domain.entity.StoreStatus;

import java.util.List;
import java.util.UUID;

/**
 * 주문 확인용 정보. 판정(영업 여부, 품절)은 order가 한다.
 * menus에는 이 가게에 속한 메뉴만 담기므로, 요청한 메뉴가 빠져 있으면 없는 메뉴다.
 */
public record StoreQuoteResultV1(
        UUID storeId,
        StoreStatus status,
        Double latitude,
        Double longitude,
        List<MenuResultV1> menus
) {
    public static StoreQuoteResultV1 of(Store store, List<Menu> menus) {
        return new StoreQuoteResultV1(store.getId(), store.getStatus(), store.getLatitude(),
                store.getLongitude(),
                menus.stream().map(MenuResultV1::from).toList());
    }
}
