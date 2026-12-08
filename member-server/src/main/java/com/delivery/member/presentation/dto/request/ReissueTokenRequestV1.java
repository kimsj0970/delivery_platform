package com.delivery.member.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * 게이트웨이가 공개 API로 넘길 때 Authorization 헤더를 지우므로,
 * 리프레시 토큰은 요청 본문으로 받는다.
 */
public record ReissueTokenRequestV1(
        @NotBlank String refreshToken
) {
}
