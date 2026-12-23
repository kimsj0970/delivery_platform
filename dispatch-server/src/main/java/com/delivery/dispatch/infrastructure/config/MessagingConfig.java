package com.delivery.dispatch.infrastructure.config;

import lib.messaging.consumer.KafkaConsumerSupport;
import lib.messaging.outbox.OutboxSupport;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * lib의 Kafka 공통 기능을 켠다.
 *  - OutboxSupport: 이벤트 발행 (dispatch.events)
 *  - KafkaConsumerSupport: 이벤트 수신 (order.events) - 중복 거르기, 재시도 후 DLT
 */
@Configuration
@Import({OutboxSupport.class, KafkaConsumerSupport.class})
public class MessagingConfig {
}
