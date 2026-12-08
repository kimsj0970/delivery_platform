package com.delivery.member.presentation.dto.request;

import com.delivery.member.application.dto.command.SignupCommandV1;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequestV1(
        @NotBlank @Email @Size(max = 100)
        String email,

        @NotBlank @Size(min = 8, max = 50)
        String password
) {
    public SignupCommandV1 toCommand() {
        return new SignupCommandV1(email, password);
    }
}
