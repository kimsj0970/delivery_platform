package com.delivery.store.infrastructure.repository;

import com.delivery.store.domain.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface JpaMenuRepository extends JpaRepository<Menu, UUID> {

    // idx_menu_store 인덱스를 탄다
    List<Menu> findAllByStoreIdAndDeletedAtIsNullOrderByNameAsc(UUID storeId);

    List<Menu> findAllByStoreIdAndIdInAndDeletedAtIsNull(UUID storeId, Collection<UUID> ids);
}
