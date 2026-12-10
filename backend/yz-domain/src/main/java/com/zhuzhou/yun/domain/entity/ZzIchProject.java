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

/** zz_ich_project 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_ich_project")
public class ZzIchProject {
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
    @TableField("project_name")
    private String projectName; // 项目名称
    @TableField("level")
    private Integer level; // 1国家级 2省级 3市级 4其他
    @TableField("category")
    private String category; // 类别
    @TableField("inheritor")
    private String inheritor; // 传承人
    @TableField("region_id")
    private Long regionId; // 所属区县
    @TableField("workshop_name")
    private String workshopName; // 工坊/街区
    @TableField("intro")
    private String intro; // 介绍
    @TableField("cover_url")
    private String coverUrl; // 封面
    @TableField("status")
    private Integer status; // 0下架 1上架
}
