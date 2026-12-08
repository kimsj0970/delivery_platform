package com.delivery.store.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lib.entity.BaseEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

/**
 * 가게. 점주(OWNER) 한 명이 여러 가게를 가질 수 있다.
 */
@Getter
@Entity
@Table(
        name = "p_store",
        indexes = {
                @Index(name = "idx_store_owner", columnList = "owner_id"),
                @Index(name = "idx_store_status", columnList = "status")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store extends BaseEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "owner_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID ownerId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    // 가게 위치 (주문·배차에 픽업 위치로 복사된다)
    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @Column(name = "min_order_amount", nullable = false)
    private int minOrderAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20)")
    private StoreStatus status;

    public static Store create(UUID ownerId, String name, String address,
                               Double latitude, Double longitude, int minOrderAmount) {
        Store store = new Store();
        store.ownerId = ownerId;
        store.name = name;
        store.address = address;
        store.latitude = latitude;
        store.longitude = longitude;
        store.minOrderAmount = minOrderAmount;
        store.status = StoreStatus.OPEN;
        return store;
    }
}
