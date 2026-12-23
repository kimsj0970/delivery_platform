package com.delivery.dispatch.infrastructure.messaging;

/**
 * dispatch가 받는·보내는 이벤트 종류 (Kafka 헤더 eventType 값)
 */
public final class EventTypes {

    private EventTypes() {}

    // 받는 것 (order.events)
    public static final String ORDER_CREATED = "OrderCreated";

    // 보내는 것 (dispatch.events)
    public static final String CALL_OFFERED = "CallOffered";
    public static final String RIDER_ASSIGNED = "RiderAssigned";
    public static final String PICKED_UP = "PickedUp";
    public static final String DELIVERED = "Delivered";
}
