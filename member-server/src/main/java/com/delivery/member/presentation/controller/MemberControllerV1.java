package com.delivery.member.presentation.controller;

import com.delivery.member.application.service.MemberCommandServiceV1;
import com.delivery.member.application.service.MemberQueryServiceV1;
import com.delivery.member.presentation.dto.request.UpdateLocationRequestV1;
import com.delivery.member.presentation.dto.response.MemberInfoResponseV1;
import lib.entity.BaseStatus;
import jakarta.validation.Valid;
import lib.web.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberControllerV1 {

    private final MemberQueryServiceV1 memberQueryService;
    private final MemberCommandServiceV1 memberCommandService;

    // 내 정보 조회 (게이트웨이가 넣어 준 사용자 ID 기준)
    @GetMapping("/me")
    public BaseResponse<MemberInfoResponseV1> readMyInfo() {
        return BaseResponse.ok(
                MemberInfoResponseV1.from(memberQueryService.readMyInfo()),
                BaseStatus.OK
        );
    }

    // 내 위치 변경 (손님: 배달받을 위치, 라이더: 현재 위치)
    @PatchMapping("/me/location")
    public BaseResponse<MemberInfoResponseV1> updateMyLocation(@Valid @RequestBody UpdateLocationRequestV1 request) {
        return BaseResponse.ok(
                MemberInfoResponseV1.from(memberCommandService.updateMyLocation(request.toCommand())),
                BaseStatus.OK
        );
    }
}
