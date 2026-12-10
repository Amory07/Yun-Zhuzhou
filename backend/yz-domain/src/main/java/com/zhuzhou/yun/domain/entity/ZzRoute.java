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

/** zz_route 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_route")
public class ZzRoute {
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
    @TableField("route_name")
    private String routeName; // 线路名称
    @TableField("theme")
    private String theme; // 主题
    @TableField("days")
    private Integer days; // 天数
    @TableField("budget_min")
    private BigDecimal budgetMin; // 预算下限
    @TableField("budget_max")
    private BigDecimal budgetMax; // 预算上限
    @TableField("intro")
    private String intro; // 线路介绍
    @TableField("cover_url")
    private String coverUrl; // 封面
    @TableField("status")
    private Integer status; // 0下架 1上架
}
