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

/** zz_ticket_type 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_ticket_type")
public class ZzTicketType {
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
    @TableField("spot_id")
    private Long spotId; // 景点ID
    @TableField("name")
    private String name; // 成人票/学生票/老人票/儿童票
    @TableField("price")
    private BigDecimal price; // 售价
    @TableField("original_price")
    private BigDecimal originalPrice; // 门市价
    @TableField("audience")
    private String audience; // 适用人群
    @TableField("refund_rule")
    private Integer refundRule; // 0不可退 1未核销可退 2随时可退
    @TableField("refund_deadline_hour")
    private Integer refundDeadlineHour; // 退款截止小时
    @TableField("stock_type")
    private Integer stockType; // 0不限 1按日 2按时段
    @TableField("daily_limit")
    private Integer dailyLimit; // 日上限
    @TableField("per_user_limit")
    private Integer perUserLimit; // 单笔限购
    @TableField("valid_days")
    private Integer validDays; // 有效期天数
    @TableField("status")
    private Integer status; // 0停售 1在售
}
