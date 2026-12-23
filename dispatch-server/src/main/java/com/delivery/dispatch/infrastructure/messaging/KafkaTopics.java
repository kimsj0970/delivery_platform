package com.delivery.dispatch.infrastructure.messaging;

/**
 * dispatch가 쓰는 Kafka 토픽 이름
 */
public final class KafkaTopics {

    private KafkaTopics() {}

    // 주문 이벤트. order가 보내고 dispatch가 받는다
    public static final String ORDER_EVENTS = "order.events";

    // 배차 이벤트 (key = orderId → 한 주문의 배차 이벤트는 같은 파티션에서 순서대로). dispatch가 보냄
    public static final String DISPATCH_EVENTS = "dispatch.events";
}
