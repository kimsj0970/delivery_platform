package com.delivery.coupon.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lib.entity.BaseTimeEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 발급된 쿠폰. 한 사용자는 한 정책에서 한 장만 받는다 (policy_id, user_id 유니크).
 */
@Getter
@Entity
@Table(
        name = "p_user_coupon",
        indexes = {
                @Index(name = "idx_user_coupon_user", columnList = "user_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_coupon_policy_user", columnNames = {"policy_id", "user_id"}),
                @UniqueConstraint(name = "uk_user_coupon_event", columnNames = {"event_id"})
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserCoupon extends BaseTimeEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "policy_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID policyId;

    @Column(name = "user_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID userId;

    // 당첨 이벤트 ID. 같은 Kafka 메시지가 두 번 와도 한 장만 발급된다
    @Column(name = "event_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID eventId;

    // Redis에서 당첨 판정된 시각 (DB 기록 시각은 created_at)
    @Column(name = "won_at", nullable = false)
    private LocalDateTime wonAt;

    public static UserCoupon create(UUID policyId, UUID userId, UUID eventId, LocalDateTime wonAt) {
        UserCoupon coupon = new UserCoupon();
        coupon.policyId = policyId;
        coupon.userId = userId;
        coupon.eventId = eventId;
        coupon.wonAt = wonAt;
        return coupon;
    }
}
