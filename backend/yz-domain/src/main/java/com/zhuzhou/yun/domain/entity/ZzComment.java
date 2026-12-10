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

/** zz_comment 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_comment")
public class ZzComment {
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
    @TableField("target_type")
    private String targetType; // strategy/spot
    @TableField("target_id")
    private Long targetId; // 目标ID
    @TableField("user_id")
    private Long userId; // 评论人
    @TableField("parent_id")
    private Long parentId; // 父评论0为一级
    @TableField("content")
    private String content; // 内容
    @TableField("audit_status")
    private Integer auditStatus; // 0待审 1通过 2驳回
    @TableField("report_count")
    private Integer reportCount; // 举报次数
}
