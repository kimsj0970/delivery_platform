package lib.messaging.consumer;

import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * 컨슈머 공통 켜기. Kafka 메시지를 받는 서버만 @Import(KafkaConsumerSupport.class)를 붙인다.
 * (@Configuration을 붙이지 않은 이유는 OutboxSupport와 같다)
 *
 * 실패 처리 (기획서 결정: 1초 간격 3번 재시도 → DLT)
 *   리스너 예외 → 1초 뒤 재시도 × 3 → 그래도 실패 → {원래 토픽}.DLT 의 같은 파티션으로 보냄 → 오프셋 커밋
 *   NonRetryableEventException(파싱 실패 등) → 재시도 없이 바로 DLT
 *
 * DLT 토픽은 받는 서버가 NewTopic으로 만든다 (파티션 수는 원래 토픽 이상이어야 한다)
 * Spring Boot는 CommonErrorHandler 빈을 리스너 컨테이너에 자동으로 붙인다.
 */
@AutoConfigurationPackage(basePackages = "lib.messaging")
public class KafkaConsumerSupport {

    public static final String DLT_SUFFIX = ".DLT";

    @Bean
    public ProcessedEventGuard processedEventGuard(ProcessedEventRepository processedEventRepository) {
        return new ProcessedEventGuard(processedEventRepository);
    }

    @Bean
    public CommonErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${custom.kafka.consumer.retry-interval-ms:1000}") long retryIntervalMs,
            @Value("${custom.kafka.consumer.max-retries:3}") long maxRetries
    ) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, ex) -> {
                    // 디스코드 알림 발송 자리 (재시도까지 모두 실패해 DLT로 보내는 시점)
                    return new TopicPartition(record.topic() + DLT_SUFFIX, record.partition());
                });

        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(retryIntervalMs, maxRetries));
        handler.addNotRetryableExceptions(NonRetryableEventException.class);
        return handler;
    }
}
