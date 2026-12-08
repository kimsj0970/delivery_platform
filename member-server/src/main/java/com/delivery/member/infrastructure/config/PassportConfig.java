package com.delivery.member.infrastructure.config;

import lib.passport.PassportIssuer;
import lib.passport.PassportProperties;
import lib.passport.PassportValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PassportConfig {

    @Bean
    public PassportProperties passportProperties(
            @Value("${custom.passport.issuer:gateway}") String issuer,
            @Value("${custom.passport.secret}") String secret,
            @Value("${custom.passport.allowed-skew-ms:300000}") long allowedSkewMs
    ) {
        return new PassportProperties(issuer, secret, allowedSkewMs);
    }

    // 들어오는 요청의 Passport 검증
    @Bean
    public PassportValidator passportValidator(PassportProperties props) {
        return new PassportValidator(props);
    }

    // 이 서비스가 다른 서비스를 호출할 때 붙일 Passport 발급 (Feign 연동 시 사용)
    @Bean
    public PassportIssuer passportIssuer(PassportProperties props) {
        return new PassportIssuer(props);
    }
}
