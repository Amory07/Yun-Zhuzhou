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

/** zz_coupon 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_coupon")
public class ZzCoupon {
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
    @TableField("coupon_name")
    private String couponName; // 券名
    @TableField("coupon_type")
    private Integer couponType; // 1满减 2折扣
    @TableField("threshold_amount")
    private BigDecimal thresholdAmount; // 门槛
    @TableField("discount_amount")
    private BigDecimal discountAmount; // 满减额
    @TableField("discount_rate")
    private BigDecimal discountRate; // 折扣率
    @TableField("total_stock")
    private Integer totalStock; // 库存1-100000
    @TableField("remain_stock")
    private Integer remainStock; // 剩余库存
    @TableField("start_time")
    private LocalDateTime startTime; // 开始
    @TableField("end_time")
    private LocalDateTime endTime; // 结束
    @TableField("status")
    private Integer status; // 0下架 1上架
}
