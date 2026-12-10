package com.zhuzhou.yun.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

public final class BizEnums {
    private BizEnums() {}

    @Getter
    @AllArgsConstructor
    public enum OrderStatus {
        WAIT_PAY(0, "待支付"), WAIT_USE(1, "待使用"), VERIFIED(2, "已核销"),
        FINISHED(3, "已完成"), CANCELLED(4, "已取消"), REFUNDING(5, "退款中"), REFUNDED(6, "已退款");

        private final int code;
        private final String label;

        public static OrderStatus of(int code) {
            return Arrays.stream(values()).filter(s -> s.code == code).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("未知订单状态 " + code));
        }
    }

    @Getter
    @AllArgsConstructor
    public enum Theme {
        GU("古", "始祖文化"), LV("绿", "生态康养"), HONG("红", "红色初心"),
        LAN("蓝", "工业文明"), CHENG("橙", "主题游乐");

        private final String code;
        private final String label;

        public static List<String> codes() {
            return Arrays.stream(values()).map(t -> t.code).toList();
        }
    }

    @Getter
    @AllArgsConstructor
    public enum AuditStatus {
        PENDING(0, "待审"), PASSED(1, "通过"), REJECTED(2, "驳回");

        private final int code;
        private final String label;
    }

    @Getter
    @AllArgsConstructor
    public enum UserType {
        TOURIST(1, "游客"), MERCHANT(2, "景区商户"), OPERATOR(3, "运营人员"), ADMIN(4, "超级管理员");

        private final int code;
        private final String label;
    }
}
