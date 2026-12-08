package com.delivery.member.application.dto.result;

import com.delivery.member.domain.entity.Member;
import lib.entity.Role;

import java.util.UUID;

public record MemberInfoResultV1(
        UUID id,
        String email,
        Role role,
        Double latitude,
        Double longitude
) {
    public static MemberInfoResultV1 from(Member member) {
        return new MemberInfoResultV1(member.getId(), member.getEmail(), member.getRole(),
                member.getLatitude(), member.getLongitude());
    }
}
