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

/** sys_oper_log 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_oper_log")
public class SysOperLog {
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
    private Long userId; // 操作人
    @TableField("operator")
    private String operator; // 账号
    @TableField("ip")
    private String ip; // IP
    @TableField("api_path")
    private String apiPath; // 接口
    @TableField("method")
    private String method; // HTTP方法
    @TableField("param_summary")
    private String paramSummary; // 入参摘要（脱敏）
    @TableField("result")
    private String result; // 结果
    @TableField("cost_ms")
    private Integer costMs; // 耗时毫秒
}
