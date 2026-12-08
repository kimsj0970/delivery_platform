package lib.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lib.passport.PassportHeaders;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 게이트웨이가 넣어 준 Trace-Id를 로그 MDC에 담는다.
 * 현재 스레드에 꼬리표(key-value)를 붙여 두고, 그 스레드에서 찍는 모든 로그에 자동으로 포함시키는 기능
 * SLF4J/Logback이 제공
 */
@Component
// 모든 필터와 코드의 로그에 traceId가 찍히게 하기 위해 우선순위를 젤 최상위로
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String traceId = request.getHeader(PassportHeaders.TRACE_ID);

        if (traceId != null && !traceId.isBlank()) {
            MDC.put("traceId", traceId);
        }

        try {
            filterChain.doFilter(request, response);
            // finally는 뒤에 오는 모든 코드가 끝난 뒤에 실행됨, filterChain.doFilter(...)가 "다음 필터와 컨트롤러 실행 후 돌아오는 호출이기 때문"
        } finally {
            MDC.clear();
        }
    }
}
