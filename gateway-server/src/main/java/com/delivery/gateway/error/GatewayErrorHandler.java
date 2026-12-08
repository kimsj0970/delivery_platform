package com.delivery.gateway.error;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

/**
 * 게이트웨이 자체에서 난 예외(라우트 없음, 서비스 다운, 타임아웃)를
 * 서비스들과 같은 ErrorResponse 모양으로 돌려준다.
 */
@Slf4j
@Component
@Order(-2) // 같은 종류의 빈이 여러 개일 때 실행 순서를 정하는 스프링 어노테이션, 낮은 순서면 우선 순위가 높음
public class GatewayErrorHandler implements WebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        var response = exchange.getResponse();

        // 이미 응답이 나가기 시작했으면 바디를 쓸 수 없다
        if (response.isCommitted()) {
            return Mono.error(ex);
        }

        HttpStatus status = map(ex);
        if (status.is5xxServerError()) {
            log.error("[GATEWAY] {} {} - {}", exchange.getRequest().getMethod(), exchange.getRequest().getPath(), ex.getMessage());
        }

        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = """
                {"status":%d,"code":"GATEWAY_%s","message":"%s","path":"%s %s"}
                """.formatted(
                status.value(),
                status.name(),
                status.getReasonPhrase(),
                exchange.getRequest().getMethod(),
                exchange.getRequest().getPath().value()
        ).trim();

        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private HttpStatus map(Throwable ex) {
        if (ex instanceof ResponseStatusException rse) {
            // 라우트 대상 서비스가 Eureka에 없으면 503이 여기로 온다
            HttpStatus resolved = HttpStatus.resolve(rse.getStatusCode().value());
            return resolved != null ? resolved : HttpStatus.INTERNAL_SERVER_ERROR;
        }
        if (ex instanceof TimeoutException) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
