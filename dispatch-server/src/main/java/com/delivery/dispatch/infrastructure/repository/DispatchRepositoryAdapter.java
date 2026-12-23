package com.delivery.dispatch.infrastructure.repository;

import com.delivery.dispatch.domain.entity.Dispatch;
import com.delivery.dispatch.domain.repository.DispatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.delivery.dispatch.domain.entity.DispatchStatus.ASSIGNED;
import static com.delivery.dispatch.domain.entity.DispatchStatus.DELIVERED;
import static com.delivery.dispatch.domain.entity.DispatchStatus.OFFERING;
import static com.delivery.dispatch.domain.entity.DispatchStatus.PICKED_UP;

@RequiredArgsConstructor
public class DispatchRepositoryAdapter implements DispatchRepository {

    private final JpaDispatchRepository jpaDispatchRepository;

    @Override
    public Dispatch save(Dispatch dispatch) {
        return jpaDispatchRepository.save(dispatch);
    }

    @Override
    public Optional<Dispatch> findByOrderId(UUID orderId) {
        return jpaDispatchRepository.findByOrderId(orderId);
    }

    @Override
    public int assign(UUID orderId, UUID riderId, LocalDateTime now) {
        return jpaDispatchRepository.assign(orderId, riderId, OFFERING, ASSIGNED, now);
    }

    @Override
    public int pickUp(UUID orderId, UUID riderId, LocalDateTime now) {
        return jpaDispatchRepository.pickUp(orderId, riderId, ASSIGNED, PICKED_UP, now);
    }

    @Override
    public int deliver(UUID orderId, UUID riderId, LocalDateTime now) {
        return jpaDispatchRepository.deliver(orderId, riderId, PICKED_UP, DELIVERED, now);
    }

    @Override
    public List<Dispatch> findOpen(int size) {
        return jpaDispatchRepository.findByStatusOrderByRequestedAtAsc(OFFERING, PageRequest.of(0, size));
    }
}
