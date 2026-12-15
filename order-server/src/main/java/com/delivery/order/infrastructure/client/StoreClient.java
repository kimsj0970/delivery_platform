package com.delivery.order.infrastructure.client;

import com.delivery.order.infrastructure.client.dto.StoreQuoteRequest;
import com.delivery.order.infrastructure.client.dto.StoreQuoteResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.UUID;

/**
 * store 서비스 HTTP 인터페이스 (Spring HTTP Service Client).
 * 구현체는 HttpClientConfig에서 RestClient로 만든다. 주소 http://store-server는 Eureka 이름으로 찾는다.
 */
@HttpExchange("/internal/stores")
public interface StoreClient {

    @PostExchange("/{storeId}/quote")
    StoreQuoteResponse quote(@PathVariable UUID storeId, @RequestBody StoreQuoteRequest request);
}
