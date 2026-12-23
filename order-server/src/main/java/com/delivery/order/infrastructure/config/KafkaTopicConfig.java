package com.delivery.order.infrastructure.config;

import com.delivery.order.infrastructure.messaging.KafkaTopics;
import lib.messaging.consumer.KafkaConsumerSupport;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * 서버가 뜰 때 토픽이 없으면 만든다 (KafkaAdmin이 NewTopic 빈을 보고 생성).
 * 이벤트를 보내는 서비스가 원래 토픽을 만들고, DLT는 받는 서비스가 만든다.
 *
 * 주의: 파티션 수는 늘릴 수만 있고 줄일 수 없다. 줄여서 실험하려면 Kafka UI에서 토픽을 지우고 재시작한다.
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic orderEventsTopic(
            @Value("${custom.kafka.topics.order-events.partitions:3}") int partitions,
            @Value("${custom.kafka.topics.replicas:1}") int replicas
    ) {
        return TopicBuilder.name(KafkaTopics.ORDER_EVENTS)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }

    // order가 받는 dispatch.events의 DLT (원래 토픽과 같은 파티션 번호로 보내므로 파티션 수를 맞춘다)
    @Bean
    public NewTopic dispatchEventsDltTopic(
            @Value("${custom.kafka.topics.dispatch-events.partitions:3}") int partitions,
            @Value("${custom.kafka.topics.replicas:1}") int replicas
    ) {
        return TopicBuilder.name(KafkaTopics.DISPATCH_EVENTS + KafkaConsumerSupport.DLT_SUFFIX)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }
}
