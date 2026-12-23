package com.delivery.dispatch.infrastructure.config;

import com.delivery.dispatch.infrastructure.messaging.KafkaTopics;
import lib.messaging.consumer.KafkaConsumerSupport;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * 서버가 뜰 때 토픽이 없으면 만든다 (KafkaAdmin이 NewTopic 빈을 보고 생성).
 * 보내는 토픽(dispatch.events)과 받는 토픽의 DLT(order.events.DLT)를 만든다.
 * 파티션 수는 늘릴 수만 있고 줄일 수 없다.
 */
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic dispatchEventsTopic(
            @Value("${custom.kafka.topics.dispatch-events.partitions:3}") int partitions,
            @Value("${custom.kafka.topics.replicas:1}") int replicas
    ) {
        return TopicBuilder.name(KafkaTopics.DISPATCH_EVENTS).partitions(partitions).replicas(replicas).build();
    }

    // order.events의 DLT (원래 파티션 번호로 보내므로 order.events와 파티션 수를 맞춘다)
    @Bean
    public NewTopic orderEventsDltTopic(
            @Value("${custom.kafka.topics.order-events.partitions:3}") int partitions,
            @Value("${custom.kafka.topics.replicas:1}") int replicas
    ) {
        return TopicBuilder.name(KafkaTopics.ORDER_EVENTS + KafkaConsumerSupport.DLT_SUFFIX)
                .partitions(partitions).replicas(replicas).build();
    }
}
