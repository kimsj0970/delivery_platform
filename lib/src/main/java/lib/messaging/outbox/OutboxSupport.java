package lib.messaging.outbox;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.Executor;

/**
 * outbox 기능 켜기. 이벤트를 발행하는 서버만 설정 클래스에 @Import(OutboxSupport.class)를 붙인다.
 *
 * - @Configuration을 붙이지 않았다: 모든 서버가 "lib" 패키지를 컴포넌트 스캔하므로,
 *   붙이면 Kafka가 없는 member·store에서도 켜져서 기동에 실패한다
 * - @AutoConfigurationPackage("lib.messaging"): JPA가 lib의 엔티티(p_outbox, p_processed_event)와
 *   저장소 인터페이스를 찾도록 스캔 범위에 추가한다. 테이블은 각 서버의 DB에 따로 생긴다
 */
@EnableAsync
@EnableScheduling
@AutoConfigurationPackage(basePackages = "lib.messaging")
public class OutboxSupport {

    @Bean
    public OutboxAppender outboxAppender(OutboxEventRepository outboxRepository,
                                         ApplicationEventPublisher applicationEventPublisher,
                                         JsonMapper jsonMapper) {
        return new OutboxAppender(outboxRepository, applicationEventPublisher, jsonMapper);
    }

    @Bean
    public OutboxKafkaSender outboxKafkaSender(KafkaTemplate<String, String> kafkaTemplate) {
        return new OutboxKafkaSender(kafkaTemplate);
    }

    @Bean
    public OutboxStatusUpdater outboxStatusUpdater(OutboxEventRepository outboxRepository) {
        return new OutboxStatusUpdater(outboxRepository);
    }

    // 커밋 직후 발행(@Async)과 발행 결과 기록을 처리하는 스레드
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

    @Bean
    public OutboxPublisher outboxPublisher(OutboxKafkaSender sender,
                                           OutboxStatusUpdater statusUpdater,
                                           // 같은 타입의 빈이 여러 개일 때 이름으로 어떤 빈을 주입할지 지정
                                           @Qualifier("outboxExecutor") Executor outboxExecutor,
                                           @Value("${custom.outbox.max-retry:10}") int maxRetry) {
        return new OutboxPublisher(sender, statusUpdater, outboxExecutor, maxRetry);
    }

    @Bean
    public OutboxRelayScheduler outboxRelayScheduler(OutboxEventRepository outboxRepository,
                                                     OutboxKafkaSender sender,
                                                     OutboxStatusUpdater statusUpdater,
                                                     @Value("${custom.outbox.relay-grace-ms:5000}") long graceMs,
                                                     @Value("${custom.outbox.max-retry:10}") int maxRetry) {
        return new OutboxRelayScheduler(outboxRepository, sender, statusUpdater, graceMs, maxRetry);
    }
}
