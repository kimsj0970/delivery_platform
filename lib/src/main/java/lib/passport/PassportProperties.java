package lib.passport;

/**
 * @param issuer        Passport 발급자 이름 (gateway)
 * @param secret        게이트웨이와 모든 서비스가 공유하는 서명 키
 * @param allowedSkewMs 발급 시각과 현재 시각의 허용 차이 (재사용 공격 완화)
 */
public record PassportProperties(String issuer, String secret, long allowedSkewMs) {
}
