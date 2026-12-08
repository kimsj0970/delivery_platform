package com.delivery.member.application.dto.result;

public record TokenResultV1(
        String accessToken,
        String refreshToken
) {
}
