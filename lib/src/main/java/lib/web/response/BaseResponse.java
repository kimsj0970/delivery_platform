package lib.web.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lib.entity.BaseStatus;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {

    private final BaseStatus status;
    private final T data;

    private BaseResponse(BaseStatus status, T data) {
        this.status = status;
        this.data = data;
    }

    // 데이터 반환
    public static <T> BaseResponse<T> ok(T data, BaseStatus status) {
        return new BaseResponse<>(status, data);
    }

    // 성공 시 아무것도 반환하지 않을 때
    public static BaseResponse<Void> ok(BaseStatus status) {
        return new BaseResponse<>(status, null);
    }
}
