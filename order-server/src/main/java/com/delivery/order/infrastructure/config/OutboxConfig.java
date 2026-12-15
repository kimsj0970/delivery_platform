package com.delivery.order.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * outbox 발행용 설정
 *  - outboxExecutor: 커밋 직후 발행(@Async)과 발행 결과 기록을 처리하는 스레드
 *  - @EnableScheduling: OutboxRelayScheduler(재발행)
 */
@Configuration
@EnableAsync
@EnableScheduling
public class OutboxConfig {

    @Bean(name = "outboxExecutor")
    public Executor outboxExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(10_000);
        executor.setThreadNamePrefix("outbox-");
        // 서버 종료 시 남은 발행 작업을 마치고 내려간다 (못 보낸 건은 PENDING으로 남아 재발행됨)
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
        return executor;
    }
}
