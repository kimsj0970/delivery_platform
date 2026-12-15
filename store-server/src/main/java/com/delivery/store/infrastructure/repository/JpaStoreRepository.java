package com.delivery.store.infrastructure.repository;

import com.delivery.store.domain.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaStoreRepository extends JpaRepository<Store, UUID> {

    Optional<Store> findByIdAndDeletedAtIsNull(UUID id);

    List<Store> findAllByDeletedAtIsNullOrderByNameAsc();
}
