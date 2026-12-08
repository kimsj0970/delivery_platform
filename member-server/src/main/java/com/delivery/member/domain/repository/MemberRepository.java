package com.delivery.member.domain.repository;

import com.delivery.member.domain.entity.Member;

import java.util.Optional;
import java.util.UUID;

/**
 * 도메인이 쓰는 저장소 포트. 구현은 infrastructure의 어댑터.
 */
public interface MemberRepository {

    Member save(Member member);

    Optional<Member> findById(UUID id);

    Optional<Member> findByEmail(String email);

    boolean existsByEmail(String email);
}
