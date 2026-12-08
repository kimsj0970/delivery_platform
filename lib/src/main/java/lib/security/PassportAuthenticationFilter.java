package lib.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lib.entity.Role;
import lib.passport.PassportHeaders;
import lib.passport.PassportValidator;
import lib.passport.ServicePassport;
import lib.passport.ServicePrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 모든 서비스 요청은 게이트웨이(또는 다른 서비스)가 서명한 Passport 헤더를 가져야 함
 * - Passport 없음 / 서명 불일치 / 시간 초과 → 401
 * - Passport만 있고 User 헤더 없음 → 공개 API 또는 시스템 호출 (loginUser = null)
 * - Passport + User 헤더 → 로그인 사용자, ROLE_{역할} 권한 부여
 *
 * 각 서비스의 SecurityConfig에서 @Bean으로 등록한다 (컴포넌트 스캔 대상 아님)
 */
@Slf4j
@RequiredArgsConstructor
public class PassportAuthenticationFilter extends OncePerRequestFilter {

    private final PassportValidator passportValidator;
    private final Set<String> permitAllPrefixes;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // 검증 없이 패스시킬 경로 리스트들인 패스포트 필터
        if (permitAllPrefixes != null && permitAllPrefixes.stream().anyMatch(path::startsWith)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 1) Passport 헤더 확인
        String issuer = request.getHeader(PassportHeaders.PASSPORT_ISSUER);
        String service = request.getHeader(PassportHeaders.PASSPORT_SERVICE);
        String iatStr = request.getHeader(PassportHeaders.PASSPORT_IAT);
        String sig = request.getHeader(PassportHeaders.PASSPORT_SIG);

        if (issuer == null || service == null || iatStr == null || sig == null) {
            unauthorized(response, "PASSPORT_MISSING");
            return;
        }

        long iat;
        try {
            iat = Long.parseLong(iatStr);
        } catch (NumberFormatException e) {
            unauthorized(response, "PASSPORT_INVALID");
            return;
        }

        if (!passportValidator.validate(new ServicePassport(issuer, service, iat, sig))) {
            unauthorized(response, "PASSPORT_INVALID");
            return;
        }

        // 2) User context (없으면 공개 API / 시스템 호출)
        String userIdStr = request.getHeader(PassportHeaders.USER_ID);
        String userRoleStr = request.getHeader(PassportHeaders.USER_ROLE);

        LoginUser loginUser = null;
        List<SimpleGrantedAuthority> authorities = List.of();

        if (userIdStr != null && userRoleStr != null) {
            try {
                UUID userId = UUID.fromString(userIdStr);
                Role role = Role.valueOf(userRoleStr.trim());
                loginUser = new LoginUser(userId, role.name());
                authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
            } catch (IllegalArgumentException e) {
                // 사용자 헤더가 이상하면 SYSTEM으로 취급하지 않고 실패 처리
                unauthorized(response, "USER_CONTEXT_INVALID");
                return;
            }
        }

        // 3) SecurityContext 설정
        ServicePrincipal principal = new ServicePrincipal(service, loginUser);
        SecurityContextHolder.getContext().setAuthentication(new PassportAuthentication(principal, authorities));

        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void unauthorized(HttpServletResponse response, String code) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":401,\"code\":\"" + code + "\",\"message\":\"내부 인증에 실패했습니다.\"}");
    }
}
