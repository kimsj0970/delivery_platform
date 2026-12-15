package com.delivery.order.infrastructure.messaging;

/**
 * order.events 토픽에 흐르는 이벤트 종류 (봉투의 eventType, Kafka 헤더 eventType에 들어간다)
 */
public final class OrderEventTypes {

    private OrderEventTypes() {}

    public static final String ORDER_CREATED = "OrderCreated";
}
