package lib.passport;

// 단순 키 이름들로 키를 꺼낼 때 쓰임
public final class PassportHeaders {

    private PassportHeaders() {}

    // Passport (게이트웨이가 서명한 내부 인증)
    public static final String PASSPORT_ISSUER = "X-Passport-Issuer";
    public static final String PASSPORT_SERVICE = "X-Passport-Service";
    public static final String PASSPORT_IAT = "X-Passport-Iat";
    public static final String PASSPORT_SIG = "X-Passport-Signature";

    // User context (게이트웨이가 JWT 검증 후 넣어 주는 값)
    public static final String USER_ID = "User-Id";
    public static final String USER_ROLE = "User-Role";
    public static final String TRACE_ID = "Trace-Id";
}