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

/** zz_topic 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_topic")
public class ZzTopic {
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
    @TableField("topic_name")
    private String topicName; // 专题名
    @TableField("main_flag")
    private Integer mainFlag; // 1首页主专题
    @TableField("start_time")
    private LocalDateTime startTime; // 开始
    @TableField("end_time")
    private LocalDateTime endTime; // 结束
    @TableField("sort_no")
    private Integer sortNo; // 排序
    @TableField("cover_url")
    private String coverUrl; // 封面
    @TableField("intro")
    private String intro; // 介绍
    @TableField("status")
    private Integer status; // 0下架 1上架
}
