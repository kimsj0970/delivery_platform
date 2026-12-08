package lib.passport;

import lombok.RequiredArgsConstructor;

/**
 *   1. 발급자가 설정과 같은가
 *   2. 발급 시각이 현재와 5분 이내인가 (너무 오래된 요청을 재사용하는 재전송 공격 완화)
 *   3. 서명이 맞는가
 */

@RequiredArgsConstructor
public class PassportValidator {

    private final PassportProperties props;

    public boolean validate(ServicePassport passport) {
        if (passport == null) return false;

        // 발급자 확인
        if (!props.issuer().equals(passport.issuer())) return false;

        // 시간 차 확인 (재사용 공격 완화)
        long skew = Math.abs(System.currentTimeMillis() - passport.issuedAt());
        if (skew > props.allowedSkewMs()) return false;

        // 서명 검증
        return PassportCrypto.verify(
                props.secret(),
                passport.issuer(),
                passport.service(),
                passport.issuedAt(),
                passport.signature()
        );
    }
}
