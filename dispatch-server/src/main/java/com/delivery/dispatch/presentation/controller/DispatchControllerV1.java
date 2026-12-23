package com.delivery.dispatch.presentation.controller;

import com.delivery.dispatch.application.service.DispatchCommandServiceV1;
import com.delivery.dispatch.application.service.DispatchQueryServiceV1;
import com.delivery.dispatch.presentation.dto.response.DispatchResponseV1;
import com.delivery.dispatch.presentation.dto.response.OpenCallResponseV1;
import lib.entity.BaseStatus;
import lib.web.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * 라이더용 배차 API. 콜은 주문 ID로 구분한다 (콜 방송·취소도 주문 ID 기준).
 */
@RestController
@RequestMapping("/api/dispatches")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RIDER')")
public class DispatchControllerV1 {

    private final DispatchCommandServiceV1 dispatchCommandService;
    private final DispatchQueryServiceV1 dispatchQueryService;

    // 열린 콜 (OFFERING, 요청 순). 라이더가 새 콜을 확인하는 용도
    @GetMapping("/open")
    public BaseResponse<List<OpenCallResponseV1>> readOpenCalls(@RequestParam(defaultValue = "20") int size) {
        return BaseResponse.ok(
                dispatchQueryService.readOpenCalls(size).stream().map(OpenCallResponseV1::from).toList(),
                BaseStatus.OK
        );
    }

    // 콜 수락: 수천 명이 동시에 눌러도 1명만 200, 나머지는 409 ALREADY_ASSIGNED
    @PostMapping("/{orderId}/accept")
    public BaseResponse<DispatchResponseV1> accept(@PathVariable UUID orderId) {
        return BaseResponse.ok(DispatchResponseV1.from(dispatchCommandService.accept(orderId)), BaseStatus.OK);
    }

    // 픽업 (배정된 라이더 본인만)
    @PostMapping("/{orderId}/pickup")
    public BaseResponse<DispatchResponseV1> pickUp(@PathVariable UUID orderId) {
        return BaseResponse.ok(DispatchResponseV1.from(dispatchCommandService.pickUp(orderId)), BaseStatus.OK);
    }

    // 배달 완료 (배정된 라이더 본인만). 라이더 진행 건수 -1
    @PostMapping("/{orderId}/complete")
    public BaseResponse<DispatchResponseV1> complete(@PathVariable UUID orderId) {
        return BaseResponse.ok(DispatchResponseV1.from(dispatchCommandService.complete(orderId)), BaseStatus.OK);
    }
}
