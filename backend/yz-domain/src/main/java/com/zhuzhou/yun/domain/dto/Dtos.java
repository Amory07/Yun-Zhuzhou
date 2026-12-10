package com.zhuzhou.yun.domain.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 接口请求 DTO 集合（类名保留 DTO 后缀语义，按业务分组便于维护）。
 *
 * <p>为满足自由填写的测试场景，所有字段均不施加 Bean Validation 强制校验：
 * 身份证号、手机号、用户名、密码等可为任意内容或留空。业务层对关键字段做空值兜底，
 * 保证任意输入都不会产生 500。</p>
 */
public final class Dtos {
    private Dtos() {}

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
        private String code;
    }

    @Data
    public static class RegisterRequest {
        private String username;
        private String password;
        private String confirmPassword;
        private String phone;
    }

    @Data
    public static class RefreshRequest {
        private String refreshToken;
    }

    @Data
    public static class PageQuery {
        private Integer pageNum = 1;
        private Integer pageSize = 10;
    }

    @Data
    public static class SpotQuery extends PageQuery {
        private String keyword;
        private Long regionId;
        private Integer level;
        private String theme;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private String sort = "composite";
    }

    @Data
    public static class OrderCreateRequest {
        private Long slotId;
        private Long ticketTypeId;
        private Integer quantity = 1;
        private String visitorName;
        private String visitorIdCard;
        private String visitorPhone;
        private Long couponId;
        private Boolean usePoints;
        private String idempotencyKey;
    }

    @Data
    public static class PayRequest {
        private Long orderId;
        private Integer channel = 3;
        private String sign;
        private String idempotencyKey;
    }

    @Data
    public static class RefundRequest {
        private Long orderId;
        private String reason;
    }

    @Data
    public static class AuditRequest {
        private Long id;
        private Integer pass;
        private String reason;
    }

    @Data
    public static class VerifyRequest {
        private String qrCode;
        private Integer verifyType = 1;
        private String deviceNo;
        private String idempotencyKey;
    }

    @Data
    public static class StrategyRequest {
        private String title;
        private Long spotId;
        private String theme;
        private String coverUrl;
        private String content;
        private List<String> images;
    }

    @Data
    public static class CommentRequest {
        private String targetType;
        private Long targetId;
        private Long parentId = 0L;
        private String content;
    }

    @Data
    public static class TargetRequest {
        private String targetType;
        private Long targetId;
    }

    @Data
    public static class ReportRequest extends TargetRequest {
        private String reason;
    }

    @Data
    public static class PlanRequest {
        private String planName;
        private List<PlanItem> items;

        @Data
        public static class PlanItem {
            private Long spotId;
            private Integer dayNo;
            private Integer sortNo;
        }
    }

    @Data
    public static class CouponRequest {
        private String couponName;
        private Integer couponType;
        private BigDecimal thresholdAmount = BigDecimal.ZERO;
        private BigDecimal discountAmount;
        private BigDecimal discountRate;
        private Integer totalStock;
        private String startTime;
        private String endTime;
    }

    @Data
    public static class TopicRequest {
        private String topicName;
        private Integer mainFlag = 0;
        private String startTime;
        private String endTime;
        private Integer sortNo = 0;
        private String intro;
        private List<Long> spotIds;
        private List<Long> strategyIds;
    }

    @Data
    public static class MerchantRequest {
        private String merchantName;
        private String creditCode;
        private String contactName;
        private String contactPhone;
        private Long regionId;
        private String licenseExpire;
    }

    @Data
    public static class FaqRequest {
        private String question;
        private String answer;
        private String category;
        private String keywords;
    }

    @Data
    public static class EventRequest {
        private String eventName;
        private Long spotId;
        private String startTime;
        private String endTime;
        private String place;
        private String intro;
    }

    @Data
    public static class NoticeRequest {
        private String title;
        private Long spotId;
        private String content;
        private Integer topFlag = 0;
    }

    @Data
    public static class ComplaintRequest {
        private String complaintType;
        private String content;
        private String phone;
    }

    @Data
    public static class QuestionRequest {
        private Long spotId;
        private String question;
    }

    @Data
    public static class InvoiceRequest {
        private Long orderId;
        private String invoiceTitle;
        private String taxNo;
        private String email;
    }

    @Data
    public static class BundleRequest {
        private String bundleName;
        private String spotIds;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer validDays = 30;
    }

    @Data
    public static class SearchRequest extends PageQuery {
        private String keyword;
        private String type = "all";
    }

    @Data
    public static class SlotRequest {
        private Long spotId;
        private String slotDate;
        private String startTime;
        private String endTime;
        private Integer capacity;
        private Integer status = 1;
    }

    @Data
    public static class TicketRequest {
        private Long spotId;
        private String name;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private String audience;
        private Integer status = 1;
    }
}
