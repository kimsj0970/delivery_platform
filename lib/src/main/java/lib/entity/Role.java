package lib.entity;

/**
 * 플랫폼 공통 역할. JWT와 Passport 헤더에 이 이름이 그대로 실린다.
 */
public enum Role {
    USER,   // 주문하는 사용자
    OWNER,  // 가게 점주
    RIDER,  // 라이더
    ADMIN   // 운영자
}
