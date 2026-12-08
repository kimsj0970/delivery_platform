package com.delivery.gateway.security.filter;

import lib.jwt.JwtTokenProvider;
import lib.jwt.TokenBody;
import lib.passport.PassportHeaders;
import lib.passport.PassportIssuer;
import lib.passport.ServicePassport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

/**
 * 1) 외부에서 들어온 Passport·사용자 헤더는 무조건 지운다 (위조 방지)
 * 2) /internal/** 는 외부에 노출하지 않는다
 * 3) 공개 API: Passport만 붙여 전달 (사용자 정보 없음)
 * 4) 그 외: JWT(access) 검증 → Passport + 사용자 헤더를 붙여 전달. JWT 자체는 내부로 넘기지 않는다
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthPreFilter implements GlobalFilter, Ordered {

    private static final String CALLER = "gateway";

    // 로그인 없이 호출 가능한 경로
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/members/signup",
            "/api/members/login",
            "/api/members/reissue-token"
    );

    // 인증 없이 통과 (게이트웨이 자체 엔드포인트 등)
    private static final List<String> WHITELIST_PREFIXES = List.of(
            "/actuator"
    );

    private final JwtTokenProvider jwtTokenProvider;
    private final PassportIssuer passportIssuer;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getPath().value();

        if (path.startsWith("/internal") || path.contains("/internal/")) {
            return reject(exchange, HttpStatus.NOT_FOUND);
        }

        if (WHITELIST_PREFIXES.stream().anyMatch(path::startsWith)
                || PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
            return forward(exchange, chain, null);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || authHeader.isBlank()) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.trim();
        if (token.regionMatches(true, 0, "Bearer", 0, 6)) {
            token = token.substring(6).trim();
        }

        if (!jwtTokenProvider.validate(token)) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        TokenBody tokenBody = jwtTokenProvider.parseJwt(token);
        if (!JwtTokenProvider.TYPE_ACCESS.equals(tokenBody.type())) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }

        return forward(exchange, chain, tokenBody);
    }

    /**
     * @param user null이면 공개 API (사용자 헤더 없이 Passport만)
     */
    private Mono<Void> forward(ServerWebExchange exchange, GatewayFilterChain chain, TokenBody user) {

        ServicePassport passport = passportIssuer.issue(CALLER);
        String traceId = UUID.randomUUID().toString();

        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .headers(h -> {
                    // 외부에서 보낸 값은 전부 제거 (위조 방지)
                    h.remove(HttpHeaders.AUTHORIZATION);
                    h.remove(PassportHeaders.PASSPORT_ISSUER);
                    h.remove(PassportHeaders.PASSPORT_SERVICE);
                    h.remove(PassportHeaders.PASSPORT_IAT);
                    h.remove(PassportHeaders.PASSPORT_SIG);
                    h.remove(PassportHeaders.USER_ID);
                    h.remove(PassportHeaders.USER_ROLE);

                    // Passport
                    h.set(PassportHeaders.PASSPORT_ISSUER, passport.issuer());
                    h.set(PassportHeaders.PASSPORT_SERVICE, passport.service());
                    h.set(PassportHeaders.PASSPORT_IAT, String.valueOf(passport.issuedAt()));
                    h.set(PassportHeaders.PASSPORT_SIG, passport.signature());
                    h.set(PassportHeaders.TRACE_ID, traceId);

                    // 사용자 정보 (게이트웨이가 JWT를 검증한 결과)
                    if (user != null) {
                        h.set(PassportHeaders.USER_ID, user.userId().toString());
                        h.set(PassportHeaders.USER_ROLE, user.role().name());
                    }
                })
                .build();

        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
