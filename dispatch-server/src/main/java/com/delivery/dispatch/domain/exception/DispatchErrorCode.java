package com.delivery.dispatch.domain.exception;

import lib.web.error.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum DispatchErrorCode implements BaseErrorCode {

    // 404
    DISPATCH_NOT_FOUND(HttpStatus.NOT_FOUND, "배차를 찾을 수 없습니다."),

    // 409: 수락 경쟁에서 진 경우
    ALREADY_ASSIGNED(HttpStatus.CONFLICT, "이미 다른 라이더에게 배정된 콜입니다."),
    RIDER_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "동시에 진행할 수 있는 배달 수를 넘었습니다."),
    ORDER_CANCELLED(HttpStatus.CONFLICT, "취소된 주문입니다."),

    // 409: 픽업·완료를 할 수 없는 상태 (내 배차가 아니거나 단계가 맞지 않음)
    INVALID_DISPATCH_STATE(HttpStatus.CONFLICT, "지금 상태에서는 처리할 수 없는 배차입니다."),

    // 503: Redis 장애·타임아웃. 재시도 없이 바로 실패를 돌려준다
    DISPATCH_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "배차 처리가 잠시 불가능합니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;
}
