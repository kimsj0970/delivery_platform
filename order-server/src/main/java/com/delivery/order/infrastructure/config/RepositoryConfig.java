package com.delivery.order.infrastructure.config;

import com.delivery.order.domain.repository.OrderRepository;
import com.delivery.order.infrastructure.repository.JpaOrderItemRepository;
import com.delivery.order.infrastructure.repository.JpaOrderRepository;
import com.delivery.order.infrastructure.repository.OrderRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RepositoryConfig {

    @Bean
    public OrderRepository orderRepository(JpaOrderRepository jpaOrderRepository, JpaOrderItemRepository jpaOrderItemRepository) {
        return new OrderRepositoryAdapter(jpaOrderRepository, jpaOrderItemRepository);
    }
}
