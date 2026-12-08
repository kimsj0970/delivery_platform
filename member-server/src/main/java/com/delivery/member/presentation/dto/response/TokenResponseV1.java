package com.delivery.member.presentation.dto.response;

import com.delivery.member.application.dto.result.TokenResultV1;

public record TokenResponseV1(
        String accessToken,
        String refreshToken
) {
    public static TokenResponseV1 from(TokenResultV1 result) {
        return new TokenResponseV1(result.accessToken(), result.refreshToken());
    }
}
