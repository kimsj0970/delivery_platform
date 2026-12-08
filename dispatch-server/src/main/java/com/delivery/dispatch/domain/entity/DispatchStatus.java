package com.delivery.dispatch.domain.entity;

// 배차 상태. OFFERING → ASSIGNED → PICKED_UP → DELIVERED, 배정 전 사용자 취소 시 CANCELLED
public enum DispatchStatus {
    OFFERING, ASSIGNED, PICKED_UP, DELIVERED, CANCELLED
}
