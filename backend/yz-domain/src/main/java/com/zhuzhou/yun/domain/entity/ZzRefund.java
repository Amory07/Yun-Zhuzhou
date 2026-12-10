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
import java.time.LocalDateTime;

/** zz_refund 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_refund")
public class ZzRefund {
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
    @TableField("refund_no")
    private String refundNo; // 退款单号
    @TableField("order_id")
    private Long orderId; // 订单ID
    @TableField("user_id")
    private Long userId; // 申请人
    @TableField("amount")
    private BigDecimal amount; // 退款金额
    @TableField("reason")
    private String reason; // 申请理由
    @TableField("status")
    private Integer status; // 0待审 1通过 2驳回
    @TableField("audit_user_id")
    private Long auditUserId; // 审批人
    @TableField("audit_remark")
    private String auditRemark; // 审批意见/驳回理由
    @TableField("refund_time")
    private LocalDateTime refundTime; // 退款完成时间
}
