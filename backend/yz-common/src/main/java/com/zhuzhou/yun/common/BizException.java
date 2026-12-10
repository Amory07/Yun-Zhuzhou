package com.zhuzhou.yun.common;

import lombok.Getter;

@Getter
public class BizException extends RuntimeException {
    private final int code;
    private final int httpStatus;

    public BizException(ErrorCode error) {
        super(error.getMessage());
        this.code = error.getCode();
        this.httpStatus = error.getHttpStatus();
    }

    public BizException(ErrorCode error, String message) {
        super(message);
        this.code = error.getCode();
        this.httpStatus = error.getHttpStatus();
    }

    public BizException(int code, String message, int httpStatus) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }
}
