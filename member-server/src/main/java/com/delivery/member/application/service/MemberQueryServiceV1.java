package com.delivery.member.application.service;

import com.delivery.member.application.dto.result.MemberInfoResultV1;
import com.delivery.member.domain.exception.MemberErrorCode;
import com.delivery.member.domain.repository.MemberRepository;
import lib.util.SecurityUtils;
import lib.web.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberQueryServiceV1 {

    private final MemberRepository memberRepository;

    @Transactional(readOnly = true)
    public MemberInfoResultV1 readMyInfo() {
        return memberRepository.findById(SecurityUtils.getCurrentUserId())
                .map(MemberInfoResultV1::from)
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));
    }
}
