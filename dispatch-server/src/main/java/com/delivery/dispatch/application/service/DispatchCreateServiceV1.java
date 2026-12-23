package com.delivery.dispatch.application.service;

import com.delivery.dispatch.application.dto.command.CreateDispatchCommandV1;
import com.delivery.dispatch.application.port.DispatchEventPort;
import com.delivery.dispatch.domain.entity.Dispatch;
import com.delivery.dispatch.domain.repository.DispatchRepository;
import lib.messaging.consumer.ProcessedEventGuard;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * OrderCreated → 배차 생성 (한 트랜잭션)
 *   ① 이미 처리한 이벤트면 건너뜀 (processed_event)
 *   ② p_dispatch 저장 (OFFERING)
 *   ③ outbox에 CallOffered 저장 → 커밋 후 dispatch.events로 발행
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchCreateServiceV1 {

    private final DispatchRepository dispatchRepository;
    private final DispatchEventPort dispatchEventPort;
    private final ProcessedEventGuard processedEventGuard;

    @Transactional
    public void createFromOrder(UUID eventId, String eventType, CreateDispatchCommandV1 command) {
        if (!processedEventGuard.firstTime(eventId, eventType)) {
            log.info("[DISPATCH] 이미 처리한 이벤트 건너뜀 eventId={} orderId={}", eventId, command.orderId());
            return;
        }

        Dispatch dispatch = dispatchRepository.save(Dispatch.create(
                command.orderId(), command.storeId(),
                command.storeLatitude(), command.storeLongitude(),
                command.deliveryLatitude(), command.deliveryLongitude()));

        dispatchEventPort.callOffered(dispatch);
    }
}
