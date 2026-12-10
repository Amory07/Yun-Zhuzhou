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
import java.time.LocalDateTime;

/** zz_invoice 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_invoice")
public class ZzInvoice {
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
    @TableField("user_id")
    private Long userId; // 用户
    @TableField("order_id")
    private Long orderId; // 订单
    @TableField("invoice_title")
    private String invoiceTitle; // 抬头
    @TableField("tax_no")
    private String taxNo; // 税号
    @TableField("email")
    private String email; // 邮箱
    @TableField("status")
    private Integer status; // 0待开 1已开 2驳回
}
