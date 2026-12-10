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

/** zz_point_record 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_point_record")
public class ZzPointRecord {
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
    private Long userId; // 用户
    @TableField("change_type")
    private Integer changeType; // 1获得 2消耗
    @TableField("points")
    private Integer points; // 变动值
    @TableField("balance")
    private Integer balance; // 变动后余额
    @TableField("biz_type")
    private String bizType; // 业务类型
    @TableField("biz_id")
    private Long bizId; // 业务ID
    @TableField("remark")
    private String remark; // 说明
}
