package lib.client;

import lib.passport.PassportHeaders;
import lib.passport.PassportIssuer;
import lib.passport.ServicePassport;
import lib.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

/**
 * 서비스 간 HTTP 호출(RestClient)에 Passport 헤더를 자동으로 붙인다.
 *
 *   order ──(Passport + User-Id/User-Role + Trace-Id)──▶ store /internal/**
 *
 * - Passport: 받는 서비스의 PassportAuthenticationFilter가 서명을 검증한다
 * - User 헤더: 지금 요청을 보낸 로그인 사용자가 있으면 그대로 넘긴다 (스케줄러·컨슈머에서 부르면 없음)
 * - Trace-Id: 로그에서 서버를 넘나드는 요청 하나를 따라가기 위해 넘긴다
 */
@RequiredArgsConstructor
public class PassportRequestInterceptor implements ClientHttpRequestInterceptor {

    private final PassportIssuer passportIssuer;
    // 호출하는 쪽 서비스 이름 (예: order-server)
    private final String serviceName;

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {

        HttpHeaders headers = request.getHeaders();

        ServicePassport passport = passportIssuer.issue(serviceName);
        headers.set(PassportHeaders.PASSPORT_ISSUER, passport.issuer());
        headers.set(PassportHeaders.PASSPORT_SERVICE, passport.service());
        headers.set(PassportHeaders.PASSPORT_IAT, String.valueOf(passport.issuedAt()));
        headers.set(PassportHeaders.PASSPORT_SIG, passport.signature());

        SecurityUtils.getCurrentUser().ifPresent(user -> {
            headers.set(PassportHeaders.USER_ID, user.id().toString());
            headers.set(PassportHeaders.USER_ROLE, user.role());
        });

        String traceId = MDC.get("traceId");
        if (traceId != null) {
            headers.set(PassportHeaders.TRACE_ID, traceId);
        }

        return execution.execute(request, body);
    }
}
