package com.delivery.order.infrastructure.client;

import com.delivery.order.application.port.StoreQueryPort;
import com.delivery.order.application.port.StoreQuote;
import com.delivery.order.domain.exception.OrderErrorCode;
import com.delivery.order.infrastructure.client.dto.StoreQuoteRequest;
import com.delivery.order.infrastructure.client.dto.StoreQuoteResponse;
import lib.web.error.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.UUID;

/**
 * store 호출 실패 처리: 재시도하지 않고 바로 실패를 돌려준다 (기획서 "서버 간 호출 실패")
 *  - 404 → STORE_NOT_FOUND
 *  - 타임아웃·연결 실패·5xx·그 밖의 오류 → STORE_UNAVAILABLE (503)
 *  - Eureka에 store 인스턴스가 하나도 없음(로드밸런서가 IllegalStateException) → STORE_UNAVAILABLE
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoreQueryAdapter implements StoreQueryPort {

    private static final String STORE_OPEN = "OPEN";
    private static final String MENU_ON_SALE = "ON_SALE";

    private final StoreClient storeClient;

    @Override
    public StoreQuote quote(UUID storeId, List<UUID> menuIds) {
        StoreQuoteResponse response;
        try {
            response = storeClient.quote(storeId, new StoreQuoteRequest(menuIds));
        } catch (HttpClientErrorException.NotFound e) {
            throw new BusinessException(OrderErrorCode.STORE_NOT_FOUND);
        } catch (RestClientException | IllegalStateException e) {
            log.warn("[STORE-CLIENT] quote 실패 storeId={} - {}", storeId, e.getMessage());
            throw new BusinessException(OrderErrorCode.STORE_UNAVAILABLE);
        }

        if (response == null) {
            throw new BusinessException(OrderErrorCode.STORE_UNAVAILABLE);
        }

        return new StoreQuote(
                response.storeId(),
                STORE_OPEN.equals(response.status()),
                response.menus().stream()
                        .map(menu -> new StoreQuote.MenuQuote(menu.id(), menu.name(), menu.price(),
                                MENU_ON_SALE.equals(menu.status())))
                        .toList()
        );
    }
}
