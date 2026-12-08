package com.delivery.member.application.dto.command;

public record UpdateLocationCommandV1(
        Double latitude,
        Double longitude
) {
}
