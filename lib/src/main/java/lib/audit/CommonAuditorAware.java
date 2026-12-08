package lib.audit;

import lib.passport.ServicePrincipal;
import lib.security.LoginUser;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

/**
 * created_by / updated_by 채우는 용
 * 로그인 사용자가 없으면(회원가입, Kafka 컨슈머, 스케줄러 등) SYSTEM UUID를 쓴다.
 */
public class CommonAuditorAware implements AuditorAware<UUID> {

    public static final UUID SYSTEM = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Override
    public Optional<UUID> getCurrentAuditor() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.of(SYSTEM);
        }

        Object principal = auth.getPrincipal();

        if (principal instanceof LoginUser loginUser && loginUser.id() != null) {
            return Optional.of(loginUser.id());
        }

        if (principal instanceof ServicePrincipal sp && sp.loginUser() != null && sp.loginUser().id() != null) {
            return Optional.of(sp.loginUser().id());
        }

        return Optional.of(SYSTEM);
    }
}
