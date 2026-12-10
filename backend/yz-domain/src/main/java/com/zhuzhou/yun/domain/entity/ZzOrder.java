package com.zhuzhou.yun.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** zz_order 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_order")
public class ZzOrder {
    @TableId(value = "id", type = IdType.AUTO)
    @TableField("id")
    private Long id; // 主键
    @TableField("create_time")
    private LocalDateTime createTime; // 创建时间
    @TableField("update_time")
    private LocalDateTime updateTime; // 更新时间
    @TableLogic
    @TableField("deleted")
    private Integer deleted; // 逻辑删除 0否 1是
    @TableField("order_no")
    private String orderNo; // yyyyMMddHHmmss+6位随机数
    @TableField("user_id")
    private Long userId; // 用户ID
    @TableField("merchant_id")
    private Long merchantId; // 商户ID
    @TableField("spot_id")
    private Long spotId; // 景点ID
    @TableField("slot_id")
    private Long slotId; // 时段ID
    @TableField("visit_date")
    private LocalDate visitDate; // 入园日期
    @TableField("visitor_name")
    private String visitorName; // 取票人
    @TableField("visitor_id_card")
    private String visitorIdCard; // 身份证密文
    @TableField("visitor_phone")
    private String visitorPhone; // 手机号密文
    @TableField("quantity")
    private Integer quantity; // 张数1-5
    @TableField("unit_price")
    private BigDecimal unitPrice; // 单价快照
    @TableField("total_amount")
    private BigDecimal totalAmount; // 应收
    @TableField("discount_amount")
    private BigDecimal discountAmount; // 优惠
    @TableField("pay_amount")
    private BigDecimal payAmount; // 实付
    @TableField("coupon_id")
    private Long couponId; // 用户券ID
    @TableField("status")
    private Integer status; // 0待支付1待使用2已核销3已完成4已取消5退款中6已退款
    @TableField("pay_channel")
    private Integer payChannel; // 1微信2支付宝3沙箱
    @TableField("pay_time")
    private LocalDateTime payTime; // 支付时间
    @TableField("verify_time")
    private LocalDateTime verifyTime; // 核销时间
    @TableField("expire_time")
    private LocalDateTime expireTime; // 创建+30分钟
    @TableField("qr_code")
    private String qrCode; // 16位核销码
    @TableField("cancel_reason")
    private String cancelReason; // 取消/驳回原因
    @TableField("version")
    private Integer version; // 乐观锁
}
