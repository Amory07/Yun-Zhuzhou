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

/** zz_relic_unit 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_relic_unit")
public class ZzRelicUnit {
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
    @TableField("relic_name")
    private String relicName; // 文物名称
    @TableField("protection_level")
    private String protectionLevel; // 保护级别
    @TableField("batch")
    private String batch; // 批次
    @TableField("region_id")
    private Long regionId; // 区县
    @TableField("address")
    private String address; // 地址
    @TableField("intro")
    private String intro; // 介绍
    @TableField("category")
    private String category; // 文保单位/传统村落/工业遗产
}
