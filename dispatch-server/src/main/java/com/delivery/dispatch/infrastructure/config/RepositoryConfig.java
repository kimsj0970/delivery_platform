package com.delivery.dispatch.infrastructure.config;

import com.delivery.dispatch.domain.repository.DispatchRepository;
import com.delivery.dispatch.infrastructure.repository.DispatchRepositoryAdapter;
import com.delivery.dispatch.infrastructure.repository.JpaDispatchRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RepositoryConfig {

    @Bean
    public DispatchRepository dispatchRepository(JpaDispatchRepository jpaDispatchRepository) {
        return new DispatchRepositoryAdapter(jpaDispatchRepository);
    }
}
