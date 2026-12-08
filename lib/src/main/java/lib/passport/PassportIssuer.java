package lib.passport;

import lombok.RequiredArgsConstructor;

/**
 *   클라이언트
 *     │  Authorization: Bearer {JWT}
 *     ▼
 *   게이트웨이 (JwtAuthPreFilter)
 *     │ ① 외부에서 온 Passport·User 헤더 전부 삭제 (위조 방지)
 *     │ ② JWT 검증 (access 토큰인지 포함)
 *     │ ③ Passport 발급(서명) + User-Id, User-Role 헤더 추가
 *     │ ④ JWT는 지우고 전달
 *     ▼
 *   각 서비스 (PassportAuthenticationFilter)
 *     │ ⑤ Passport 서명·시간·발급자 검증 (실패 → 401)
 *     │ ⑥ User 헤더로 로그인 사용자 구성, ROLE_xxx 권한 부여
 *     ▼
 *   컨트롤러 (SecurityUtils로 사용자 ID 획득)
 **/


@RequiredArgsConstructor
public class PassportIssuer {

    private final PassportProperties props;

    public ServicePassport issue(String serviceName) {
        long now = System.currentTimeMillis();
        String issuer = props.issuer();
        String sig = PassportCrypto.sign(props.secret(), issuer, serviceName, now);
        return new ServicePassport(issuer, serviceName, now, sig);
    }
}
