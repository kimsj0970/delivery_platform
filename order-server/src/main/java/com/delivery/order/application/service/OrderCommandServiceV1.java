package com.delivery.order.application.service;

import com.delivery.order.application.dto.command.CreateOrderCommandV1;
import com.delivery.order.application.dto.command.OrderLineV1;
import com.delivery.order.application.dto.result.OrderResultV1;
import com.delivery.order.application.port.StoreQueryPort;
import com.delivery.order.application.port.StoreQuote;
import com.delivery.order.domain.entity.Order;
import com.delivery.order.domain.exception.OrderErrorCode;
import lib.util.SecurityUtils;
import lib.web.error.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 주문 생성 흐름
 *  ① 같은 Idempotency-Key로 만든 주문이 있으면 그대로 돌려준다 (재시도·중복 클릭)
 *  ② store quote 호출 (트랜잭션 밖) → 가격·가게 위치·영업 여부 확정
 *  ③ 판정: 영업 중인지, 메뉴가 이 가게 것인지, 품절인지
 *  ④ 주문 + 항목 + outbox를 한 트랜잭션으로 저장 (OrderWriterV1)
 *  ⑤ 동시에 같은 키로 두 요청이 들어와 ①을 둘 다 통과했다면, 늦은 쪽은 유니크 위반 → 먼저 만든 주문을 돌려준다
 *
 * 결제 단계가 없으므로 주문 생성 = 결제 완료로 본다. 커밋 직후 OrderCreated가 Kafka(order.events)로 나간다.
 */
@Slf4j
@Service
public class OrderCommandServiceV1 {

    private static final int MAX_IDEMPOTENCY_KEY_LENGTH = 64;

    private final StoreQueryPort storeQueryPort;
    private final OrderWriterV1 orderWriter;

    public OrderCommandServiceV1(StoreQueryPort storeQueryPort, OrderWriterV1 orderWriter) {
        this.storeQueryPort = storeQueryPort;
        this.orderWriter = orderWriter;
    }

    public OrderResultV1 createOrder(CreateOrderCommandV1 command) {
        UUID userId = SecurityUtils.getCurrentUserId();
        String idempotencyKey = validateIdempotencyKey(command.idempotencyKey());

        // ① 이미 처리한 요청은 값을 꺼내서 return으로 종료
        Optional<OrderResultV1> existing = orderWriter.findByIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }

        // 같은 메뉴가 여러 줄로 오면 수량을 합친다 (요청 순서 유지)
        Map<UUID, Integer> quantities = new LinkedHashMap<>();
        //                                                    ① 키(UUID)     ② 값(Integer)    ③ 합치는 함수
        command.items().forEach(item -> quantities.merge(item.menuId(), item.quantity(), Integer::sum));

        // ② store 확인 (실패하면 STORE_NOT_FOUND / STORE_UNAVAILABLE)
        StoreQuote quote = storeQueryPort.quote(command.storeId(), new ArrayList<>(quantities.keySet()));

        // ③ 금액 추출
        List<OrderLineV1> lines = toOrderLines(quote, quantities);
        int menuAmount = lines.stream().mapToInt(OrderLineV1::amount).sum();

        Order order = Order.create(userId, command.storeId(), menuAmount, idempotencyKey);

        // ④ 저장, ⑤ 동시 중복 요청
        try {
            return orderWriter.create(order, lines);
        } catch (DataIntegrityViolationException e) {
            log.info("[ORDER] 같은 Idempotency-Key 동시 요청, 기존 주문 반환 userId={} key={}", userId, idempotencyKey);
            return orderWriter.findByIdempotencyKey(userId, idempotencyKey).orElseThrow(() -> e);
        }
    }

    private List<OrderLineV1> toOrderLines(StoreQuote quote, Map<UUID, Integer> quantities) {
        if (!quote.open()) {
            throw new BusinessException(OrderErrorCode.STORE_CLOSED);
        }

        List<OrderLineV1> lines = new ArrayList<>();
        quantities.forEach((menuId, quantity) -> {
            StoreQuote.MenuQuote menu = quote.findMenu(menuId)
                    .orElseThrow(() -> new BusinessException(OrderErrorCode.MENU_NOT_IN_STORE));
            if (!menu.onSale()) {
                throw new BusinessException(OrderErrorCode.MENU_SOLD_OUT);
            }
            lines.add(new OrderLineV1(menu.menuId(), menu.name(), menu.price(), quantity));
        });
        return lines;
    }

    private String validateIdempotencyKey(String idempotencyKey) {
        String key = idempotencyKey == null ? "" : idempotencyKey.trim();
        if (key.isEmpty() || key.length() > MAX_IDEMPOTENCY_KEY_LENGTH) {
            throw new BusinessException(OrderErrorCode.INVALID_IDEMPOTENCY_KEY);
        }
        return key;
    }
}
