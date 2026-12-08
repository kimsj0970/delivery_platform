package com.delivery.member.infrastructure.repository;

import com.delivery.member.domain.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaMemberRepository extends JpaRepository<Member, UUID> {

    Optional<Member> findByEmailAndDeletedAtIsNull(String email);

    boolean existsByEmail(String email);
}
