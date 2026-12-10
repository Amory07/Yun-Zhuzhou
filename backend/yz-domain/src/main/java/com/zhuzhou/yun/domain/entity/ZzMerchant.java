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
import java.time.LocalDate;
import java.time.LocalDateTime;

/** zz_merchant 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_merchant")
public class ZzMerchant {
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
    @TableField("merchant_name")
    private String merchantName; // 主体名称
    @TableField("credit_code")
    private String creditCode; // 统一社会信用代码
    @TableField("contact_name")
    private String contactName; // 联系人
    @TableField("contact_phone")
    private String contactPhone; // 联系电话密文
    @TableField("region_id")
    private Long regionId; // 区县
    @TableField("license_url")
    private String licenseUrl; // 资质附件
    @TableField("license_expire")
    private LocalDate licenseExpire; // 资质到期日
    @TableField("status")
    private Integer status; // 0待审 1正常 2过期停售
}
