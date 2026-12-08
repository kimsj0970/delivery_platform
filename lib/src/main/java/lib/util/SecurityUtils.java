package lib.util;

import lib.entity.Role;
import lib.passport.ServicePrincipal;
import lib.security.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Optional<LoginUser> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return Optional.empty();

        Object principal = authentication.getPrincipal();

        if (principal instanceof LoginUser loginUser) {
            return Optional.of(loginUser);
        }
        if (principal instanceof ServicePrincipal sp && sp.loginUser() != null) {
            return Optional.of(sp.loginUser());
        }
        return Optional.empty();
    }

    // 로그인 사용자 ID (인증 필수). 컨트롤러·서비스에서 사용자 식별은 항상 이 값만 쓴다(요청 본문 값 금지).
    public static UUID getCurrentUserId() {
        return getCurrentUser()
                .map(LoginUser::id)
                .orElseThrow(() -> new IllegalStateException("인증된 사용자(userId)가 없습니다."));
    }

    public static Role getCurrentRole() {
        return getCurrentUser()
                .map(u -> Role.valueOf(u.role()))
                .orElseThrow(() -> new IllegalStateException("인증된 사용자(role)가 없습니다."));
    }

    public static boolean hasRole(Role role) {
        return getCurrentUser()
                .map(u -> Role.valueOf(u.role()) == role)
                .orElse(false);
    }
}
