package com.delivery.store.domain.repository;

import com.delivery.store.domain.entity.Store;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 도메인이 쓰는 가게 저장소 포트. 구현은 infrastructure의 어댑터.
 */
public interface StoreRepository {

    Optional<Store> findById(UUID id);

    List<Store> findAll();
}
