package lib.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 관리 대상 테이블(회원, 가게, 메뉴 등)용.
 * 생성/수정 시각 + 생성/수정자 + 소프트 삭제.
 *
 * 이력성 테이블(outbox, processed_event, 발급 쿠폰, 콜 제안 이력 등)에는 쓰지 않고 BaseTimeEntity를 쓴다.
 * 주의: @Modifying는 자동으로 채워지지 않으므로 updated_at 쿼리에 직접 넣는다.
 */
@Getter
@MappedSuperclass
public abstract class BaseEntity extends BaseTimeEntity {

    @CreatedBy
    @Column(name = "created_by", updatable = false, nullable = false, columnDefinition = "BINARY(16)")
    protected UUID createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", nullable = false, columnDefinition = "BINARY(16)")
    protected UUID updatedBy;

    @Column(name = "deleted_by", columnDefinition = "BINARY(16)")
    protected UUID deletedBy;

    @Column(name = "deleted_at")
    protected LocalDateTime deletedAt;

    public void delete(UUID userId) {
        this.deletedBy = userId;
        this.deletedAt = LocalDateTime.now();
    }

    public void recover() {
        this.deletedBy = null;
        this.deletedAt = null;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
