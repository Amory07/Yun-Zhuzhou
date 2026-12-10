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

/** zz_message 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_message")
public class ZzMessage {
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
    private Long userId; // 接收人
    @TableField("msg_type")
    private String msgType; // pay/verify/refund/audit/system
    @TableField("title")
    private String title; // 标题
    @TableField("content")
    private String content; // 内容
    @TableField("read_flag")
    private Integer readFlag; // 0未读 1已读
    @TableField("retry_count")
    private Integer retryCount; // 推送重试次数
}
