package com.delivery.order.application.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * store에서 받아 온 주문 확인용 정보 (store의 enum·DTO에 묶이지 않도록 order 쪽 모양으로 바꿔 둔다)
 *
 * @param menus 이 가게에 속한 메뉴 중 요청한 것만. 요청한 메뉴가 없으면 다른 가게 메뉴이거나 없는 메뉴다
 */
public record StoreQuote(
        UUID storeId,
        boolean open,
        List<MenuQuote> menus
) {
    public record MenuQuote(UUID menuId, String name, int price, boolean onSale) {
    }

    public Optional<MenuQuote> findMenu(UUID menuId) {
        return menus.stream().filter(menu -> menu.menuId().equals(menuId)).findFirst();
    }
}
