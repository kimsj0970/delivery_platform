package com.delivery.member.application.dto.command;

public record LoginCommandV1(
        String email,
        String password
) {
}
