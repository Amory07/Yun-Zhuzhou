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

/** sys_user 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_user")
public class SysUser {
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
    @TableField("username")
    private String username; // 登录账号
    @TableField("password")
    private String password; // BCrypt cost=10
    @TableField("real_name")
    private String realName; // 真实姓名
    @TableField("phone")
    private String phone; // 手机号 AES-256-GCM
    @TableField("id_card")
    private String idCard; // 身份证 AES-256-GCM
    @TableField("user_type")
    private Integer userType; // 1游客 2商户 3运营 4超管
    @TableField("status")
    private Integer status; // 0禁用 1启用
    @TableField("point_balance")
    private Integer pointBalance; // 积分余额
    @TableField("member_level")
    private Integer memberLevel; // 会员等级 1-5
    @TableField("avatar_url")
    private String avatarUrl; // 头像
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime; // 最后登录时间
}
