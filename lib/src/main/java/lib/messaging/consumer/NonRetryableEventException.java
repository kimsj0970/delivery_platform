package lib.messaging.consumer;

/**
 * 다시 시도해도 똑같이 실패할 메시지 (헤더 없음, JSON 파싱 실패 등).
 * 재시도 없이 바로 DLT로 보낸다.
 */
public class NonRetryableEventException extends RuntimeException {

    public NonRetryableEventException(String message) {
        super(message);
    }

    public NonRetryableEventException(String message, Throwable cause) {
        super(message, cause);
    }
}
