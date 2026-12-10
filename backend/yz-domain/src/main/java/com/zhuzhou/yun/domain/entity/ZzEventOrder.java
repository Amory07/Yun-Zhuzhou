package com.zhuzhou.yun.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 活动订单（与景区预约订单分离） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_event_order")
public class ZzEventOrder {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("order_no")
    private String orderNo;
    @TableField("event_id")
    private Long eventId;
    @TableField("ticket_id")
    private Long ticketId;
    @TableField("user_id")
    private Long userId;
    @TableField("ticket_name")
    private String ticketName;
    @TableField("visitor_name")
    private String visitorName;
    @TableField("visitor_id_card")
    private String visitorIdCard;
    @TableField("visitor_phone")
    private String visitorPhone;
    @TableField("quantity")
    private Integer quantity;
    @TableField("unit_price")
    private BigDecimal unitPrice;
    @TableField("total_amount")
    private BigDecimal totalAmount;
    @TableField("pay_amount")
    private BigDecimal payAmount;
    @TableField("status")
    private Integer status;
    @TableField("qr_code")
    private String qrCode;
    @TableField("expire_time")
    private LocalDateTime expireTime;
    @TableField("pay_time")
    private LocalDateTime payTime;
    @TableField("create_time")
    private LocalDateTime createTime;
    @TableField("update_time")
    private LocalDateTime updateTime;
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
