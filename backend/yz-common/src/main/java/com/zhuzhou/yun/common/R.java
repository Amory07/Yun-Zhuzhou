package com.zhuzhou.yun.common;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/** 统一响应体：code/message/data/traceId/timestamp 五字段，禁止返回裸对象或裸数组。 */
@Data
public class R<T> {
    private int code;
    private String message;
    private T data;
    private String traceId;
    private String timestamp;

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = 0;
        r.message = "success";
        r.data = data;
        r.traceId = TraceContext.traceId();
        r.timestamp = OffsetDateTime.now(ZoneId.of("Asia/Shanghai")).toString();
        return r;
    }

    public static <T> R<T> ok() { return ok(null); }

    public static <T> R<T> fail(ErrorCode code) { return fail(code.getCode(), code.getMessage()); }

    public static <T> R<T> fail(ErrorCode error, String message) {
        return fail(error.getCode(), message);
    }

    public static <T> R<T> fail(int code, String message) {
        R<T> r = new R<>();
        r.code = code;
        r.message = message;
        r.traceId = TraceContext.traceId();
        r.timestamp = OffsetDateTime.now(ZoneId.of("Asia/Shanghai")).toString();
        return r;
    }
}
