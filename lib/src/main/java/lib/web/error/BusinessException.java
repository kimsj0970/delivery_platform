package lib.web.error;

import lombok.Getter;

/**
 * 예상된 비즈니스 실패(소진, 중복, 이미 배차됨 등).
 * 정상 흐름의 일부이므로 스택 트레이스를 만들지 않는다(대량 실패 시 비용 절감).
 */
@Getter
public class BusinessException extends RuntimeException {

    private final BaseErrorCode errorCode;

    public BusinessException(BaseErrorCode errorCode) {
        super(errorCode.getMessage(), null, false, false);
        this.errorCode = errorCode;
    }
}
