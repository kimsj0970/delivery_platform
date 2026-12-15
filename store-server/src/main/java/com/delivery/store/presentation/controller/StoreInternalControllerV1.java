package com.delivery.store.presentation.controller;

import com.delivery.store.application.service.StoreQueryServiceV1;
import com.delivery.store.presentation.dto.request.StoreQuoteRequestV1;
import com.delivery.store.presentation.dto.response.StoreQuoteResponseV1;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * 서비스 간 호출 전용. 게이트웨이에 라우트가 없어 외부에서는 부를 수 없다.
 * 응답은 BaseResponse로 감싸지 않는다 (호출하는 쪽이 바로 역직렬화하기 쉽게).
 */
@RestController
@RequestMapping("/internal/stores")
@RequiredArgsConstructor
public class StoreInternalControllerV1 {

    private final StoreQueryServiceV1 storeQueryService;

    // 주문 확인용 정보: 가게 상태·위치 + 요청한 메뉴의 현재 가격·상태
    @PostMapping("/{storeId}/quote")
    public StoreQuoteResponseV1 quote(@PathVariable UUID storeId,
                                      @Valid @RequestBody StoreQuoteRequestV1 request) {
        return StoreQuoteResponseV1.from(storeQueryService.quote(storeId, request.menuIds()));
    }
}
