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

/** zz_verify_record 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_verify_record")
public class ZzVerifyRecord {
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
    @TableField("order_id")
    private Long orderId; // 订单ID
    @TableField("qr_code")
    private String qrCode; // 被扫描的核销码
    @TableField("verify_user_id")
    private Long verifyUserId; // 核销操作人
    @TableField("verify_type")
    private Integer verifyType; // 1扫码 2手工
    @TableField("device_no")
    private String deviceNo; // 设备号
    @TableField("result")
    private Integer result; // 1成功 0失败
    @TableField("fail_reason")
    private String failReason; // 失败原因
}
