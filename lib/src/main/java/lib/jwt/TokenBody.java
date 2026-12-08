package lib.jwt;

import lib.entity.Role;

import java.util.UUID;

/**
 * JWT 본문. type은 access / refresh 구분.
 */
public record TokenBody(
        UUID userId,
        Role role,
        String type
) {
}
