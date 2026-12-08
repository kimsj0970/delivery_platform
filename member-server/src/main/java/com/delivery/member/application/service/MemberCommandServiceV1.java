package com.delivery.member.application.service;

import com.delivery.member.application.dto.command.UpdateLocationCommandV1;
import com.delivery.member.application.dto.result.MemberInfoResultV1;
import com.delivery.member.domain.entity.Member;
import com.delivery.member.domain.exception.MemberErrorCode;
import com.delivery.member.domain.repository.MemberRepository;
import lib.util.SecurityUtils;
import lib.web.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberCommandServiceV1 {

    private final MemberRepository memberRepository;

    // 손님은 배달받을 위치, 라이더는 현재 위치를 갱신한다
    @Transactional
    public MemberInfoResultV1 updateMyLocation(UpdateLocationCommandV1 command) {
        Member member = memberRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.MEMBER_NOT_FOUND));

        member.updateLocation(command.latitude(), command.longitude());
        return MemberInfoResultV1.from(member);
    }
}
