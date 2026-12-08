package lib.passport;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

// 서명을 만들고 검증
public final class PassportCrypto {

    private PassportCrypto() {}

    private static final String HMAC_ALG = "HmacSHA256";

    /** 서명 대상 문자열: issuer|service|issuedAt
     * issuer|service|issuedAt 문자열을 HMAC-SHA256으로 서명
     **/
    public static String sign(String secret, String issuer, String service, long issuedAt) {
        String data = issuer + "|" + service + "|" + issuedAt;
        try {
            // "비밀 키 + 데이터"를 넣으면 그 키를 아는 사람만 만들 수 있는 서명값을 계산해 주는 도구
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALG));
            // HMAC의 결과는 문자열이 아니라 원시 바이트 단위임 (SHA-256이면 32바이트)
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Passport sign failed", e);
        }
    }

    /**
     * 서명을 다시 계산해 받은 서명과 비교함
     * MessageDigest.isEqual로 상수 시간 비교를 해서 응답 시간 차이로 서명을 추측하는 공격을 막음
     */
    public static boolean verify(String secret, String issuer, String service, long issuedAt, String signature) {
        if (signature == null || signature.isBlank()) return false;
        String expected = sign(secret, issuer, service, issuedAt);
        // 시간 차 공격 방지용 상수 시간 비교
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8));
    }
}
