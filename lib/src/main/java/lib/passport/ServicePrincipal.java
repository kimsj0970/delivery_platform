package lib.passport;

import lib.security.LoginUser;

/**
 * @param callerService 요청을 보낸 쪽 (gateway 또는 다른 서비스 이름)
 * @param loginUser     로그인 사용자 (공개 API나 시스템 호출이면 null)
 */
public record ServicePrincipal(
        String callerService,
        LoginUser loginUser
) {
}
