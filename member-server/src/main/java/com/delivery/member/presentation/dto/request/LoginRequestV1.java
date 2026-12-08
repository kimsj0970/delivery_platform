package com.delivery.member.presentation.dto.request;

import com.delivery.member.application.dto.command.LoginCommandV1;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestV1(
        @NotBlank String email,
        @NotBlank String password
) {
    public LoginCommandV1 toCommand() {
        return new LoginCommandV1(email, password);
    }
}
