package com.delivery.order.domain.exception;

import lib.web.error.BaseErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum OrderErrorCode implements BaseErrorCode {

    // 400
    INVALID_IDEMPOTENCY_KEY(HttpStatus.BAD_REQUEST, "Idempotency-Key는 1~64자여야 합니다."),
    MENU_NOT_IN_STORE(HttpStatus.BAD_REQUEST, "가게에 없는 메뉴가 포함되어 있습니다."),

    // 404
    STORE_NOT_FOUND(HttpStatus.NOT_FOUND, "가게를 찾을 수 없습니다."),

    // 409
    STORE_CLOSED(HttpStatus.CONFLICT, "영업 중인 가게가 아닙니다."),
    MENU_SOLD_OUT(HttpStatus.CONFLICT, "품절된 메뉴가 포함되어 있습니다."),

    // 503: store 호출 실패(타임아웃·장애). 서버는 재시도하지 않고, 사용자가 같은 Idempotency-Key로 다시 보내면 된다
    STORE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "가게 정보를 확인할 수 없습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;
}
