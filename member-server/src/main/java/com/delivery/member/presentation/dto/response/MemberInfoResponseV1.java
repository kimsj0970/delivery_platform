package com.delivery.member.presentation.dto.response;

import com.delivery.member.application.dto.result.MemberInfoResultV1;
import lib.entity.Role;

import java.util.UUID;

public record MemberInfoResponseV1(
        UUID id,
        String email,
        Role role,
        Double latitude,
        Double longitude
) {
    public static MemberInfoResponseV1 from(MemberInfoResultV1 result) {
        return new MemberInfoResponseV1(result.id(), result.email(), result.role(),
                result.latitude(), result.longitude());
    }
}
