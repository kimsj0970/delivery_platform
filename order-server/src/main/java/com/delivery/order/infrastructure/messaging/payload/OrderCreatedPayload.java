package com.delivery.order.infrastructure.messaging.payload;

import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 페이로드는 Kafka로 나가는 이벤트별 메시지 본문(DTO)을 모아두는 곳
 * OrderCreated 내용.
 *  - dispatch: 배차 생성에 픽업 위치(가게)·배달 위치가 필요하다
 *  - notification: 주문자(userId)에게 "주문 접수" 알림
 */
public record OrderCreatedPayload(
        UUID orderId,
        UUID userId,
        UUID storeId,
        int totalAmount,
        Double storeLatitude,
        Double storeLongitude,
        Double deliveryLatitude,
        Double deliveryLongitude,
        List<Item> items,
        LocalDateTime orderedAt
) {
    public record Item(UUID menuId, String menuName, int quantity) {
    }

    public static OrderCreatedPayload of(Order order, List<OrderItem> items) {
        return new OrderCreatedPayload(
                order.getId(), order.getUserId(), order.getStoreId(), order.getTotalAmount(),
                order.getStoreLatitude(), order.getStoreLongitude(),
                order.getDeliveryLatitude(), order.getDeliveryLongitude(),
                items.stream().map(item -> new Item(item.getMenuId(), item.getMenuName(), item.getQuantity())).toList(),
                order.getCreatedAt()
        );
    }
}
