package com.delivery.order.application.service;

import com.delivery.order.application.dto.command.OrderLineV1;
import com.delivery.order.application.dto.result.OrderResultV1;
import com.delivery.order.application.port.OrderEventPort;
import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.entity.OrderItem;
import com.delivery.order.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 주문의 DB 작업만 모아 둔 곳.
 * OrderCommandServiceV1과 나눈 이유:
 *  1) store 호출(HTTP)은 트랜잭션 밖에서 해야 DB 커넥션을 붙잡고 기다리지 않는다
 *  2) 유니크 위반으로 롤백된 트랜잭션 밖에서 예외를 잡아 기존 주문을 다시 조회해야 한다
 */
@Service
@RequiredArgsConstructor
public class OrderWriterV1 {

    private final OrderRepository orderRepository;
    private final OrderEventPort orderEventPort;

    // 주문 + 주문 항목 + outbox(OrderCreated)를 한 트랜잭션으로 저장한다
    @Transactional
    public OrderResultV1 create(Order order, List<OrderLineV1> lines) {
        Order saved = orderRepository.save(order);

        List<OrderItem> items = orderRepository.saveItems(lines.stream()
                .map(line -> OrderItem.create(saved.getId(), line.menuId(), line.menuName(),
                        line.unitPrice(), line.quantity()))
                .toList());

        orderEventPort.orderCreated(saved, items);
        return OrderResultV1.of(saved, items);
    }

    @Transactional(readOnly = true)
    public Optional<OrderResultV1> findByIdempotencyKey(UUID userId, String idempotencyKey) {
        return orderRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey)
                .map(order -> OrderResultV1.of(order, orderRepository.findItemsByOrderId(order.getId())));
    }
}
