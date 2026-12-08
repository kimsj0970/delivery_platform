package com.delivery.order.domain.entity;

// 주문 상태. CREATED → DISPATCHING → RIDER_ASSIGNED → PICKED_UP → DELIVERED, 라이더 배정 전 사용자 취소 시 CANCELLED
public enum OrderStatus {
    CREATED, DISPATCHING, RIDER_ASSIGNED, PICKED_UP, DELIVERED, CANCELLED
}
