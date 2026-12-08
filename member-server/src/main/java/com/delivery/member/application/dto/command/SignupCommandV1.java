package com.delivery.member.application.dto.command;

public record SignupCommandV1(
        String email,
        String password
) {
}
