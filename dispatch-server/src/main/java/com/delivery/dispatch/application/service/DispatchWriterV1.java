package com.delivery.dispatch.application.service;

import com.delivery.dispatch.application.dto.result.DispatchResultV1;
import com.delivery.dispatch.application.port.DispatchEventPort;
import com.delivery.dispatch.domain.entity.Dispatch;
import com.delivery.dispatch.domain.entity.DispatchStatus;
import com.delivery.dispatch.domain.exception.DispatchErrorCode;
import com.delivery.dispatch.domain.repository.DispatchRepository;
import lib.web.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 배차의 DB 작업만 모아 둔 곳 (조건부 UPDATE + outbox를 한 트랜잭션으로).
 * DispatchCommandServiceV1과 나눈 이유: Redis 판정·되돌리기는 트랜잭션 밖에서 해야
 * "DB 롤백 후 Redis 되돌리기" 순서를 지킬 수 있다.
 */
@Service
@RequiredArgsConstructor
public class DispatchWriterV1 {

    private final DispatchRepository dispatchRepository;
    private final DispatchEventPort dispatchEventPort;

    // OFFERING → ASSIGNED. Redis에서 이긴 라이더만 여기까지 온다 (DB는 최종 방어선)
    @Transactional
    public DispatchResultV1 assign(UUID orderId, UUID riderId) {
        LocalDateTime now = LocalDateTime.now();
        if (dispatchRepository.assign(orderId, riderId, now) == 0) {
            Dispatch dispatch = getDispatch(orderId);
            throw new BusinessException(dispatch.getStatus() == DispatchStatus.CANCELLED
                    ? DispatchErrorCode.ORDER_CANCELLED
                    : DispatchErrorCode.ALREADY_ASSIGNED);
        }
        dispatchEventPort.riderAssigned(orderId, riderId, now);
        return new DispatchResultV1(orderId, riderId, DispatchStatus.ASSIGNED, now);
    }

    // ASSIGNED → PICKED_UP (배정된 라이더 본인만)
    @Transactional
    public DispatchResultV1 pickUp(UUID orderId, UUID riderId) {
        LocalDateTime now = LocalDateTime.now();
        if (dispatchRepository.pickUp(orderId, riderId, now) == 0) {
            getDispatch(orderId);
            throw new BusinessException(DispatchErrorCode.INVALID_DISPATCH_STATE);
        }
        dispatchEventPort.pickedUp(orderId, riderId, now);
        return new DispatchResultV1(orderId, riderId, DispatchStatus.PICKED_UP, now);
    }

    // PICKED_UP → DELIVERED (배정된 라이더 본인만)
    @Transactional
    public DispatchResultV1 deliver(UUID orderId, UUID riderId) {
        LocalDateTime now = LocalDateTime.now();
        if (dispatchRepository.deliver(orderId, riderId, now) == 0) {
            getDispatch(orderId);
            throw new BusinessException(DispatchErrorCode.INVALID_DISPATCH_STATE);
        }
        dispatchEventPort.delivered(orderId, riderId, now);
        return new DispatchResultV1(orderId, riderId, DispatchStatus.DELIVERED, now);
    }

    private Dispatch getDispatch(UUID orderId) {
        return dispatchRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BusinessException(DispatchErrorCode.DISPATCH_NOT_FOUND));
    }
}
