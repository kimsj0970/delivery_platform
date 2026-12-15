package com.delivery.store.infrastructure.repository;

import com.delivery.store.domain.entity.Store;
import com.delivery.store.domain.repository.StoreRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class StoreRepositoryAdapter implements StoreRepository {

    private final JpaStoreRepository jpaStoreRepository;

    @Override
    public Optional<Store> findById(UUID id) {
        return jpaStoreRepository.findByIdAndDeletedAtIsNull(id);
    }

    @Override
    public List<Store> findAll() {
        return jpaStoreRepository.findAllByDeletedAtIsNullOrderByNameAsc();
    }
}
