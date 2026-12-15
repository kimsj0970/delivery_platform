package com.delivery.order.application.port;

import java.util.List;
import java.util.UUID;

/**
 * store 서비스 조회 포트. 구현은 infrastructure/client (HTTP 인터페이스 + RestClient).
 */
public interface StoreQueryPort {

    StoreQuote quote(UUID storeId, List<UUID> menuIds);
}
