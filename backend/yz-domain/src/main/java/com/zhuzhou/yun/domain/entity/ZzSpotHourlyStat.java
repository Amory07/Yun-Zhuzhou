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

/** zz_spot_hourly_stat 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_spot_hourly_stat")
public class ZzSpotHourlyStat {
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
    @TableField("stat_hour")
    private LocalDateTime statHour; // 统计小时
    @TableField("pv")
    private Long pv; // 浏览
    @TableField("fav")
    private Integer fav; // 收藏
    @TableField("ord")
    private Integer ord; // 订单
    @TableField("pay_amount")
    private BigDecimal payAmount; // 支付金额
}
