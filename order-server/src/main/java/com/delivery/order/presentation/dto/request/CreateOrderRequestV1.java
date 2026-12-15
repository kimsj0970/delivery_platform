package com.delivery.order.presentation.dto.request;

import com.delivery.order.application.dto.command.CreateOrderCommandV1;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

/**
 * 주문 요청. 가격은 받지 않는다 (store에서 주문 시점 가격을 확인해 쓴다).
 * 사용자 ID도 받지 않는다 (게이트웨이가 넣어 준 User-Id만 쓴다).
 * 픽업·배달 위치도 받지 않는다 (주문 생성 시 임의 좌표로 넣는다).
 */
public record CreateOrderRequestV1(
        @NotNull
        UUID storeId,

        @NotEmpty @Size(max = 20)
        List<@Valid @NotNull Item> items
) {
    public record Item(
            @NotNull UUID menuId,
            @Min(1) @Max(99) int quantity
    ) {
    }

    public CreateOrderCommandV1 toCommand(String idempotencyKey) {
        return new CreateOrderCommandV1(
                storeId,
                items.stream().map(item -> new CreateOrderCommandV1.Item(item.menuId(), item.quantity())).toList(),
                idempotencyKey
        );
    }
}
