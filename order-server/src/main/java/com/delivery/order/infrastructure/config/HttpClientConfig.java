package com.delivery.order.infrastructure.config;

import com.delivery.order.infrastructure.client.StoreClient;
import lib.client.PassportRequestInterceptor;
import lib.passport.PassportIssuer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.time.Duration;

/**
 * 서비스 간 호출 설정 (Spring HTTP 인터페이스 + RestClient)
 *
 *   StoreClient (인터페이스) ─▶ HttpServiceProxyFactory가 구현체 생성
 *        └─ RestClient
 *             ├─ @LoadBalanced: http://store-server → Eureka에서 인스턴스 하나를 골라 실제 주소로 바꾼다
 *             ├─ PassportRequestInterceptor: Passport·User·Trace 헤더 자동 부착
 *             └─ 타임아웃: 연결 0.5초, 응답 1초 (1초 넘으면 재시도 없이 바로 실패)
 */
@Configuration
public class HttpClientConfig {

    // 일반 빌더. 이게 없으면 Eureka 클라이언트가 아래의 @LoadBalanced 빌더를 가져다 써서
    // Eureka 서버 주소(localhost)를 서비스 이름으로 해석해 등록에 실패한다
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    // 서비스 이름(lb)으로 호출하는 RestClient의 공통 빌더. 클라이언트마다 clone()해서 쓴다
    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public StoreClient storeClient(
            @LoadBalanced RestClient.Builder builder,
            PassportIssuer passportIssuer,
            @Value("${spring.application.name}") String serviceName,
            @Value("${custom.client.store.connect-timeout-ms:500}") long connectTimeoutMs,
            @Value("${custom.client.store.read-timeout-ms:1000}") long readTimeoutMs
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        RestClient restClient = builder.clone()
                .baseUrl("http://store-server")
                .requestFactory(requestFactory)
                .requestInterceptor(new PassportRequestInterceptor(passportIssuer, serviceName))
                .build();

        return HttpServiceProxyFactory
                .builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(StoreClient.class);
    }
}
