package com.delivery.store.infrastructure.repository;

import com.delivery.store.domain.entity.Menu;
import com.delivery.store.domain.repository.MenuRepository;
import lombok.RequiredArgsConstructor;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class MenuRepositoryAdapter implements MenuRepository {

    private final JpaMenuRepository jpaMenuRepository;

    @Override
    public List<Menu> findAllByStoreId(UUID storeId) {
        return jpaMenuRepository.findAllByStoreIdAndDeletedAtIsNullOrderByNameAsc(storeId);
    }

    @Override
    public List<Menu> findAllByStoreIdAndIdIn(UUID storeId, Collection<UUID> menuIds) {
        return jpaMenuRepository.findAllByStoreIdAndIdInAndDeletedAtIsNull(storeId, menuIds);
    }
}
