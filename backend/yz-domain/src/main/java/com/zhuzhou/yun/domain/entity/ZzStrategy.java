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

/** zz_strategy 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_strategy")
public class ZzStrategy {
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
    @TableField("title")
    private String title; // 标题5-100字
    @TableField("author_id")
    private Long authorId; // 作者
    @TableField("spot_id")
    private Long spotId; // 关联景点
    @TableField("theme")
    private String theme; // 主题
    @TableField("cover_url")
    private String coverUrl; // 封面
    @TableField("content")
    private String content; // 正文50-5000字
    @TableField("image_count")
    private Integer imageCount; // 配图1-9
    @TableField("audit_status")
    private Integer auditStatus; // 0待审 1通过 2驳回
    @TableField("audit_user_id")
    private Long auditUserId; // 审核人
    @TableField("audit_remark")
    private String auditRemark; // 驳回理由不少于10字
    @TableField("view_count")
    private Long viewCount; // 浏览量
    @TableField("like_count")
    private Integer likeCount; // 点赞量
    @TableField("top_flag")
    private Integer topFlag; // 0普通 1置顶
}
