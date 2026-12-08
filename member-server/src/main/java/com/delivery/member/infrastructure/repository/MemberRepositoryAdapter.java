package com.delivery.member.infrastructure.repository;

import com.delivery.member.domain.entity.Member;
import com.delivery.member.domain.repository.MemberRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class MemberRepositoryAdapter implements MemberRepository {

    private final JpaMemberRepository jpaMemberRepository;

    @Override
    public Member save(Member member) {
        // 바로 flush해서 이메일 유니크 제약 위반을 서비스 안에서 잡을 수 있게 한다
        return jpaMemberRepository.saveAndFlush(member);
    }

    @Override
    public Optional<Member> findById(UUID id) {
        return jpaMemberRepository.findById(id)
                .filter(member -> !member.isDeleted());
    }

    @Override
    public Optional<Member> findByEmail(String email) {
        return jpaMemberRepository.findByEmailAndDeletedAtIsNull(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        // 탈퇴 회원 이메일도 유니크 제약에 걸리므로 삭제 여부와 상관없이 확인
        return jpaMemberRepository.existsByEmail(email);
    }
}
