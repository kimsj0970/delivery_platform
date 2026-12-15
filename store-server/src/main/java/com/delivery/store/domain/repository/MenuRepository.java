package com.delivery.store.domain.repository;

import com.delivery.store.domain.entity.Menu;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * 도메인이 쓰는 메뉴 저장소 포트. 구현은 infrastructure의 어댑터.
 */
public interface MenuRepository {

    List<Menu> findAllByStoreId(UUID storeId);

    // 이 가게에 속한 메뉴 중 요청한 ID만 (다른 가게 메뉴는 결과에서 빠진다)
    List<Menu> findAllByStoreIdAndIdIn(UUID storeId, Collection<UUID> menuIds);
}
