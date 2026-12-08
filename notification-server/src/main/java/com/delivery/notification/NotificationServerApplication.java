package com.delivery.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

// JPA가 없으므로 lib 전체가 아니라 필요한 패키지만 스캔한다 (lib.web.error는 JPA 예외를 참조함)
@SpringBootApplication(scanBasePackages = {
        "com.delivery.notification",
        "lib.web.filter"
})
public class NotificationServerApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
        SpringApplication.run(NotificationServerApplication.class, args);
    }
}
