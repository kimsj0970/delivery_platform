package com.delivery.store.application.service;

import com.delivery.store.application.dto.result.MenuResultV1;
import com.delivery.store.application.dto.result.StoreQuoteResultV1;
import com.delivery.store.application.dto.result.StoreResultV1;
import com.delivery.store.domain.entity.Menu;
import com.delivery.store.domain.entity.Store;
import com.delivery.store.domain.exception.StoreErrorCode;
import com.delivery.store.domain.repository.MenuRepository;
import com.delivery.store.domain.repository.StoreRepository;
import lib.web.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StoreQueryServiceV1 {

    private final StoreRepository storeRepository;
    private final MenuRepository menuRepository;

    public List<StoreResultV1> readStores() {
        return storeRepository.findAll().stream()
                .map(StoreResultV1::from)
                .toList();
    }

    public List<MenuResultV1> readMenus(UUID storeId) {
        getStore(storeId);
        return menuRepository.findAllByStoreId(storeId).stream()
                .map(MenuResultV1::from)
                .toList();
    }

    // order가 주문을 만들기 직전에 호출한다 (가격·위치·영업 상태를 주문 시점 값으로 확정)
    public StoreQuoteResultV1 quote(UUID storeId, List<UUID> menuIds) {
        Store store = getStore(storeId);
        List<Menu> menus = menuRepository.findAllByStoreIdAndIdIn(storeId, menuIds);
        return StoreQuoteResultV1.of(store, menus);
    }

    private Store getStore(UUID storeId) {
        return storeRepository.findById(storeId)
                .orElseThrow(() -> new BusinessException(StoreErrorCode.STORE_NOT_FOUND));
    }
}
