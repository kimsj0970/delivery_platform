package com.delivery.store.infrastructure.config;

import com.delivery.store.domain.repository.MenuRepository;
import com.delivery.store.domain.repository.StoreRepository;
import com.delivery.store.infrastructure.repository.JpaMenuRepository;
import com.delivery.store.infrastructure.repository.JpaStoreRepository;
import com.delivery.store.infrastructure.repository.MenuRepositoryAdapter;
import com.delivery.store.infrastructure.repository.StoreRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RepositoryConfig {

    @Bean
    public StoreRepository storeRepository(JpaStoreRepository jpaStoreRepository) {
        return new StoreRepositoryAdapter(jpaStoreRepository);
    }

    @Bean
    public MenuRepository menuRepository(JpaMenuRepository jpaMenuRepository) {
        return new MenuRepositoryAdapter(jpaMenuRepository);
    }
}
