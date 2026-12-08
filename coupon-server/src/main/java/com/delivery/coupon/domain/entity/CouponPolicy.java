package com.delivery.coupon.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lib.entity.BaseEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 쿠폰 정책. 운영자가 등록하고, 정해진 시각에 선착순으로 발급한다.
 */
@Getter
@Entity
@Table(
        name = "p_coupon_policy",
        indexes = {
                @Index(name = "idx_coupon_policy_opens_at", columnList = "opens_at")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponPolicy extends BaseEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "discount_amount", nullable = false)
    private int discountAmount;

    // 총 발급 수량과 실제 발급 수 (DB 최종 방어선: issued_quantity < total_quantity 조건부 UPDATE)
    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity;

    @Column(name = "issued_quantity", nullable = false)
    private int issuedQuantity;

    // 발급이 열리는 시각과 닫히는 시각
    @Column(name = "opens_at", nullable = false)
    private LocalDateTime opensAt;

    @Column(name = "closes_at", nullable = false)
    private LocalDateTime closesAt;

    // 발급된 쿠폰의 사용 기한
    @Column(name = "usable_until", nullable = false)
    private LocalDateTime usableUntil;

    public static CouponPolicy create(String name, int discountAmount, int totalQuantity,
                                      LocalDateTime opensAt, LocalDateTime closesAt, LocalDateTime usableUntil) {
        CouponPolicy policy = new CouponPolicy();
        policy.name = name;
        policy.discountAmount = discountAmount;
        policy.totalQuantity = totalQuantity;
        policy.issuedQuantity = 0;
        policy.opensAt = opensAt;
        policy.closesAt = closesAt;
        policy.usableUntil = usableUntil;
        return policy;
    }
}
