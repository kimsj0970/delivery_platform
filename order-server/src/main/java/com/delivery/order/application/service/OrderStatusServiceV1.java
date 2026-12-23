package com.delivery.order.application.service;

import com.delivery.order.domain.repository.OrderRepository;
import lib.messaging.consumer.ProcessedEventGuard;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.UUID;

import static com.delivery.order.domain.entity.OrderStatus.CREATED;
import static com.delivery.order.domain.entity.OrderStatus.DELIVERED;
import static com.delivery.order.domain.entity.OrderStatus.DISPATCHING;
import static com.delivery.order.domain.entity.OrderStatus.PICKED_UP;
import static com.delivery.order.domain.entity.OrderStatus.RIDER_ASSIGNED;

/**
 * 배차 이벤트로 주문 상태를 바꾼다. 상태 전이는 조건부 UPDATE로만 한다.
 *
 * 이벤트 순서가 뒤바뀌어도 안전하게 "이전 단계 어디서든 앞으로만" 간다.
 * (예: 재발행 때문에 CallOffered가 RiderAssigned보다 늦게 와도 RIDER_ASSIGNED가 DISPATCHING으로 돌아가지 않는다)
 *
 *   CallOffered   : CREATED                                      → DISPATCHING
 *   RiderAssigned : CREATED, DISPATCHING                         → RIDER_ASSIGNED (+ riderId)
 *   PickedUp      : CREATED, DISPATCHING, RIDER_ASSIGNED         → PICKED_UP
 *   Delivered     : CREATED, DISPATCHING, RIDER_ASSIGNED, PICKED_UP → DELIVERED
 *   CANCELLED인 주문은 어떤 이벤트로도 바뀌지 않는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStatusServiceV1 {

    private static final String CALL_OFFERED = "CallOffered";
    private static final String RIDER_ASSIGNED_EVENT = "RiderAssigned";
    private static final String PICKED_UP_EVENT = "PickedUp";
    private static final String DELIVERED_EVENT = "Delivered";

    private final OrderRepository orderRepository;
    private final ProcessedEventGuard processedEventGuard;

    @Transactional
    public void apply(UUID eventId, String eventType, UUID orderId, UUID riderId) {
        if (!processedEventGuard.firstTime(eventId, eventType)) {
            log.info("[ORDER] 이미 처리한 이벤트 건너뜀 eventId={} type={}", eventId, eventType);
            return;
        }

        // 각 케이스: "현재 상태가 from 목록 안에 있을 때만" 다음 상태로 바꾼다 (조건부 UPDATE).
        // 바뀐 행 수를 돌려주며, 0이면 이미 지난 단계이거나 취소된 주문이라 아무것도 안 한 것이다.
        int updated = switch (eventType) {
            // 배차 서버가 라이더들에게 콜을 보냄 → 주문이 막 생성된 상태(CREATED)일 때만 "배차 중"으로
            // (이미 라이더가 배정됐는데 이 이벤트가 뒤늦게 오면 조건에 안 맞아 무시된다)
            case CALL_OFFERED -> orderRepository.changeStatus(orderId, EnumSet.of(CREATED), DISPATCHING);

            // 라이더가 콜을 수락해 배정됨 → 상태를 "라이더 배정"으로 바꾸고 riderId도 함께 저장
            // CALL_OFFERED보다 먼저 도착해도(CREATED) 처리되도록 CREATED·DISPATCHING 둘 다 허용
            case RIDER_ASSIGNED_EVENT -> orderRepository.assignRider(orderId, riderId, EnumSet.of(CREATED, DISPATCHING));

            // 라이더가 가게에서 음식을 픽업함 → "픽업 완료"로
            // 앞선 이벤트가 유실·지연돼도 따라잡을 수 있게 CREATED~RIDER_ASSIGNED 어디서든 허용
            case PICKED_UP_EVENT -> orderRepository.changeStatus(orderId,
                    EnumSet.of(CREATED, DISPATCHING, RIDER_ASSIGNED), PICKED_UP);

            // 배달 완료 → "배달 완료"로. 마지막 단계라 이전 단계 어디서든 허용
            case DELIVERED_EVENT -> orderRepository.changeStatus(orderId,
                    EnumSet.of(CREATED, DISPATCHING, RIDER_ASSIGNED, PICKED_UP), DELIVERED);

            // order가 관심 없는 이벤트 (예: dispatch가 나중에 추가할 종류). 에러 없이 무시하고 ack
            default -> -1;
        };

        if (updated == 0) {
            log.info("[ORDER] 상태 변경 없음 (이미 지난 단계이거나 취소됨) orderId={} type={}", orderId, eventType);
        }
    }
}
