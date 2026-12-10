package com.zhuzhou.yun.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** 文档 1.9 定义的错误码，业务错误统一 HTTP 200，认证/权限/校验按表映射。 */
@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(0, "success", 200),
    PARAM_INVALID(10001, "参数校验失败", 400),
    NOT_FOUND(10002, "资源不存在", 404),
    LOGIN_FAILED(20001, "账号或密码错误", 401),
    TOKEN_INVALID(20002, "令牌失效或过期", 401),
    NO_PERMISSION(30001, "无接口访问权限", 403),
    STOCK_NOT_ENOUGH(40001, "时段库存不足", 200),
    LIMIT_EXCEEDED(40002, "超出限购数量", 200),
    STATUS_NOT_ALLOWED(40003, "订单状态不允许该操作", 200),
    QR_USED(40004, "核销码已使用", 200),
    QR_EXPIRED(40005, "核销码已过期", 200),
    COUPON_UNAVAILABLE(40006, "优惠券不可用", 200),
    REFUND_TIMEOUT(40007, "已超过可退时限", 200),
    DUPLICATE_REQUEST(40008, "重复提交", 200),
    INTERNAL_ERROR(50001, "系统内部错误", 500);

    private final int code;
    private final String message;
    private final int httpStatus;
}
