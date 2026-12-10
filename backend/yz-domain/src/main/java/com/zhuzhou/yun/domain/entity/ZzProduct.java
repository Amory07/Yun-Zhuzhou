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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** zz_product 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_product")
public class ZzProduct {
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
    @TableField("product_name")
    private String productName; // 商品名称
    @TableField("ich_id")
    private Long ichId; // 关联非遗
    @TableField("price")
    private BigDecimal price; // 价格
    @TableField("cover_url")
    private String coverUrl; // 封面
    @TableField("external_url")
    private String externalUrl; // 外链，为空则不显示购买按钮
    @TableField("intro")
    private String intro; // 介绍
    @TableField("status")
    private Integer status; // 0下架 1上架
}
