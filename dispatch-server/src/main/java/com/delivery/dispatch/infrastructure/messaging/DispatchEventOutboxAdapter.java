package com.delivery.dispatch.infrastructure.messaging;

import com.delivery.dispatch.application.port.DispatchEventPort;
import com.delivery.dispatch.domain.entity.Dispatch;
import com.delivery.dispatch.infrastructure.messaging.payload.CallOfferedPayload;
import com.delivery.dispatch.infrastructure.messaging.payload.DispatchProgressPayload;
import lib.messaging.outbox.OutboxAppender;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 배차 이벤트를 outbox에 저장한다 (배차 변경과 같은 트랜잭션). key = orderId
 */
@Component
@RequiredArgsConstructor
public class DispatchEventOutboxAdapter implements DispatchEventPort {

    private final OutboxAppender outboxAppender;

    @Override
    public void callOffered(Dispatch dispatch) {
        append(dispatch.getOrderId(), EventTypes.CALL_OFFERED, CallOfferedPayload.from(dispatch));
    }

    @Override
    public void riderAssigned(UUID orderId, UUID riderId, LocalDateTime at) {
        append(orderId, EventTypes.RIDER_ASSIGNED, new DispatchProgressPayload(orderId, riderId, at));
    }

    @Override
    public void pickedUp(UUID orderId, UUID riderId, LocalDateTime at) {
        append(orderId, EventTypes.PICKED_UP, new DispatchProgressPayload(orderId, riderId, at));
    }

    @Override
    public void delivered(UUID orderId, UUID riderId, LocalDateTime at) {
        append(orderId, EventTypes.DELIVERED, new DispatchProgressPayload(orderId, riderId, at));
    }

    private void append(UUID orderId, String eventType, Object payload) {
        outboxAppender.append(KafkaTopics.DISPATCH_EVENTS, orderId.toString(), eventType, payload);
    }
}
