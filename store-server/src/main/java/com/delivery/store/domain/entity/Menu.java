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
 * 메뉴. 가게 ID로 묶어 조회한다.
 */
@Getter
@Entity
@Table(
        name = "p_menu",
        indexes = {
                @Index(name = "idx_menu_store", columnList = "store_id")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Menu extends BaseEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;

    @Column(name = "store_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID storeId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "price", nullable = false)
    private int price;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, columnDefinition = "VARCHAR(20)")
    private MenuStatus status;

    public static Menu create(UUID storeId, String name, int price) {
        Menu menu = new Menu();
        menu.storeId = storeId;
        menu.name = name;
        menu.price = price;
        menu.status = MenuStatus.ON_SALE;
        return menu;
    }
}
