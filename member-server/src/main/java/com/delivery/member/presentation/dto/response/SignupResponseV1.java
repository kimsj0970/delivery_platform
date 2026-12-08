package com.delivery.member.presentation.dto.response;

import com.delivery.member.application.dto.result.SignupResultV1;

import java.util.UUID;

public record SignupResponseV1(
        UUID memberId
) {
    public static SignupResponseV1 from(SignupResultV1 result) {
        return new SignupResponseV1(result.memberId());
    }
}
