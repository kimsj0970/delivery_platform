package com.delivery.store.presentation.controller;

import com.delivery.store.application.service.StoreQueryServiceV1;
import com.delivery.store.presentation.dto.response.MenuResponseV1;
import com.delivery.store.presentation.dto.response.StoreResponseV1;
import lib.entity.BaseStatus;
import lib.web.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreControllerV1 {

    private final StoreQueryServiceV1 storeQueryService;

    // 가게 목록
    @GetMapping
    public BaseResponse<List<StoreResponseV1>> readStores() {
        return BaseResponse.ok(
                storeQueryService.readStores().stream().map(StoreResponseV1::from).toList(),
                BaseStatus.OK
        );
    }

    // 가게의 메뉴 목록 (품절 메뉴도 함께 보여 준다)
    @GetMapping("/{storeId}/menus")
    public BaseResponse<List<MenuResponseV1>> readMenus(@PathVariable UUID storeId) {
        return BaseResponse.ok(
                storeQueryService.readMenus(storeId).stream().map(MenuResponseV1::from).toList(),
                BaseStatus.OK
        );
    }
}
