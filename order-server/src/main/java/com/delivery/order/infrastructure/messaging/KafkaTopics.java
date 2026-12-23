package com.delivery.order.infrastructure.messaging;

/**
 * order가 쓰는 Kafka 토픽 이름
 */
public final class KafkaTopics {

    private KafkaTopics() {}

    // 주문 이벤트 (key = orderId → 같은 주문의 이벤트는 같은 파티션으로 가서 순서가 지켜진다). order가 보냄
    public static final String ORDER_EVENTS = "order.events";

    // 배차 이벤트 (key = orderId). dispatch가 보내고 order가 받는다
    public static final String DISPATCH_EVENTS = "dispatch.events";
}
