package com.delivery.order.presentation.controller;

import com.delivery.order.application.service.OrderCommandServiceV1;
import com.delivery.order.presentation.dto.request.CreateOrderRequestV1;
import com.delivery.order.presentation.dto.response.OrderResponseV1;
import jakarta.validation.Valid;
import lib.entity.BaseStatus;
import lib.web.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderControllerV1 {

    private final OrderCommandServiceV1 orderCommandService;

    /**
     * 주문 생성 (결제 완료로 간주)
     * 커밋 직후 OrderCreated가 Kafka(order.events)로 나간다.
     * Idempotency-Key키를 같은 키로 다시 보내면 새 주문을 만들지 않고 처음 만든 주문을 돌려준다.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER')")
    public BaseResponse<OrderResponseV1> createOrder(
            @RequestHeader("Idempotency-Key") String idempotencyKey, @Valid @RequestBody CreateOrderRequestV1 request) {
        return BaseResponse.ok(OrderResponseV1.from(orderCommandService.createOrder(request.toCommand(idempotencyKey))), BaseStatus.CREATED);
    }
}
