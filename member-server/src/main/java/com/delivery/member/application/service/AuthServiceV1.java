package com.delivery.member.application.service;

import com.delivery.member.application.dto.command.LoginCommandV1;
import com.delivery.member.application.dto.command.SignupCommandV1;
import com.delivery.member.application.dto.result.SignupResultV1;
import com.delivery.member.application.dto.result.TokenResultV1;
import com.delivery.member.domain.entity.Member;
import com.delivery.member.domain.exception.MemberErrorCode;
import com.delivery.member.domain.repository.MemberRepository;
import lib.entity.Role;
import lib.jwt.JwtTokenProvider;
import lib.jwt.TokenBody;
import lib.web.error.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceV1 {

    // 회원가입 기본값: 역할은 USER, 기본 좌표는 서울시청
    private static final Role DEFAULT_ROLE = Role.USER;
    private static final double DEFAULT_LATITUDE = 37.5665;
    private static final double DEFAULT_LONGITUDE = 126.9780;

    private final MemberRepository memberRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SignupResultV1 signup(SignupCommandV1 command) {

        if (memberRepository.existsByEmail(command.email())) {
            throw new BusinessException(MemberErrorCode.EMAIL_ALREADY_EXISTS);
        }

        Member member = Member.create(
                command.email(),
                passwordEncoder.encode(command.password()),
                DEFAULT_ROLE,
                DEFAULT_LATITUDE,
                DEFAULT_LONGITUDE
        );

        try {
            // created_by / updated_by는 감사 기능이 SYSTEM UUID로 채운다 (가입 시점엔 로그인 사용자가 없음)
            Member saved = memberRepository.save(member);
            return new SignupResultV1(saved.getId());
        } catch (DataIntegrityViolationException e) {
            // 동시에 같은 이메일로 가입한 경우 유니크 제약에서 걸림
            throw new BusinessException(MemberErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    @Transactional(readOnly = true)
    public TokenResultV1 login(LoginCommandV1 command) {

        Member member = memberRepository.findByEmail(command.email())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.INVALID_CREDENTIALS));

        if (!passwordEncoder.matches(command.password(), member.getPassword())) {
            throw new BusinessException(MemberErrorCode.INVALID_CREDENTIALS);
        }

        return issueTokens(member);
    }

    @Transactional(readOnly = true)
    public TokenResultV1 reissue(String refreshToken) {

        if (refreshToken == null || !jwtTokenProvider.validate(refreshToken)) {
            throw new BusinessException(MemberErrorCode.INVALID_REFRESH_TOKEN);
        }

        TokenBody body = jwtTokenProvider.parseJwt(refreshToken);
        if (!JwtTokenProvider.TYPE_REFRESH.equals(body.type())) {
            throw new BusinessException(MemberErrorCode.INVALID_REFRESH_TOKEN);
        }

        // 탈퇴했거나 역할이 바뀐 경우를 반영하기 위해 DB에서 다시 읽는다
        Member member = memberRepository.findById(body.userId())
                .orElseThrow(() -> new BusinessException(MemberErrorCode.INVALID_REFRESH_TOKEN));

        return new TokenResultV1(
                jwtTokenProvider.issueAccessToken(member.getId(), member.getRole()),
                refreshToken
        );
    }

    private TokenResultV1 issueTokens(Member member) {
        return new TokenResultV1(
                jwtTokenProvider.issueAccessToken(member.getId(), member.getRole()),
                jwtTokenProvider.issueRefreshToken(member.getId(), member.getRole())
        );
    }
}
