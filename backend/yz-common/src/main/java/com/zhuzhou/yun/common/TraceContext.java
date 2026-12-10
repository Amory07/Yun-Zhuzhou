package com.zhuzhou.yun.common;

import org.slf4j.MDC;

/** traceId 上下文，所有响应与异常日志共用。 */
public final class TraceContext {
    private static final String KEY = "traceId";

    private TraceContext() {}

    public static String traceId() {
        String id = MDC.get(KEY);
        if (id == null) {
            id = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            MDC.put(KEY, id);
        }
        return id;
    }
}
