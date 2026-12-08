package com.delivery.member.infrastructure.config;

import lib.passport.PassportValidator;
import lib.security.PassportAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Set;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // 로그인 없이 호출 가능한 경로 (게이트웨이의 PUBLIC_PATHS와 맞춘다)
    private static final String[] PUBLIC_PATHS = {
            "/api/members/signup",
            "/api/members/login",
            "/api/members/reissue-token"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, PassportValidator passportValidator) throws Exception {

        // 필터를 @Bean으로 등록하면 서블릿 필터로도 한 번 더 등록되므로, 여기서 직접 생성한다
        PassportAuthenticationFilter passportFilter = new PassportAuthenticationFilter(
                passportValidator,
                Set.of("/actuator", "/error", "/favicon.ico")
        );

        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**", "/error").permitAll()
                        .requestMatchers(PUBLIC_PATHS).permitAll()
                        // 서비스 간 호출 전용 (Passport만 있으면 통과)
                        .requestMatchers("/internal/**").authenticated()
                        // 나머지는 로그인 사용자만
                        .anyRequest().hasAnyRole("USER", "OWNER", "RIDER", "ADMIN")
                )
                .addFilterBefore(passportFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
