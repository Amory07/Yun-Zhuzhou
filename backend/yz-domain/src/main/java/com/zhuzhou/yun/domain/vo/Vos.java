package com.zhuzhou.yun.domain.vo;

import com.zhuzhou.yun.domain.entity.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** 响应 VO 集合，避免直接暴露实体字段。 */
public final class Vos {
    private Vos() {}

    @Data
    public static class LoginVO {
        private String accessToken;
        private String refreshToken;
        private Integer userType;
        private String realName;
        private List<String> permissions;
    }

    @Data
    public static class HomeVO {
        private List<ZzScenicSpot> banners;
        private List<Map<String, Object>> themes;
        private List<ZzScenicSpot> recommends;
        private List<ZzTopic> topics;
    }

    @Data
    public static class SpotDetailVO {
        private ZzScenicSpot spot;
        private List<ZzTicketType> ticketTypes;
        private List<ZzScenicSpot> nearby;
        private List<ZzComment> comments;
        private List<RecommendVO> recommends;
    }

    @Data
    public static class RecommendVO {
        private Long spotId;
        private String name;
        private BigDecimal score;
        private String reason;
    }

    @Data
    public static class HotSpotVO {
        private Long spotId;
        private String name;
        private BigDecimal hotScore;
        private Long pv;
        private Integer fav;
        private Integer ord;
        private BigDecimal score;
        private Boolean isNew;
    }

    @Data
    public static class OrderVO {
        private Long id;
        private String orderNo;
        private Long spotId;
        private String spotName;
        private String visitDate;
        private String startTime;
        private String visitorName;
        private String visitorIdCard;
        private String visitorPhone;
        private Integer quantity;
        private BigDecimal totalAmount;
        private BigDecimal discountAmount;
        private BigDecimal payAmount;
        private Integer status;
        private String qrCode;
        private String expireTime;
        private String payTime;
        private String verifyTime;
    }

    @Data
    public static class AnalyticsOverviewVO {
        private Long todayOrders;
        private Long todayVerified;
        private Long inPark;
        private BigDecimal todayRevenue;
        private BigDecimal conversionRate;
        private Boolean delayed;
    }

    @Data
    public static class SearchVO {
        private List<ZzScenicSpot> spots;
        private List<ZzStrategy> strategies;
        private List<ZzIchProject> ichProjects;
    }

    @Data
    public static class TicketVO {
        private Long slotId;
        private String slotDate;
        private String startTime;
        private String endTime;
        private Integer capacity;
        private Integer remain;
        private List<ZzTicketType> ticketTypes;
    }
}
