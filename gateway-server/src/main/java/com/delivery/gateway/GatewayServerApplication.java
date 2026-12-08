package com.delivery.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 게이트웨이는 WebFlux 방식으로 스프링의 웹 프레임워크 중 논블로킹 방식임,기다리는 동안 그 스레드가 다른 요청을 처리
 * lib에서는 JWT검증(lib.jwt)과 Passport 발급(lib.passport)만 쓴다.
 * lib의 servlet 전용 클래스(필터, 예외 핸들러)는 스캔하지 않는다.
 */
@SpringBootApplication(scanBasePackages = {
        "com.delivery.gateway",
        "lib.jwt",
        "lib.passport"
})
public class GatewayServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayServerApplication.class, args);
    }
}
