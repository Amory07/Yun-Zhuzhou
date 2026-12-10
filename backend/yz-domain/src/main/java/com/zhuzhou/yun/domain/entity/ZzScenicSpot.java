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

/** zz_scenic_spot 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_scenic_spot")
public class ZzScenicSpot {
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
    @TableField("spot_code")
    private String spotCode; // 唯一编码 ZZ-区县缩写-序号
    @TableField("name")
    private String name; // 景点全称
    @TableField("region_id")
    private Long regionId; // 所属区县
    @TableField("level")
    private Integer level; // A级 2/3/4/5
    @TableField("theme")
    private String theme; // 古绿红蓝橙
    @TableField("category")
    private String category; // 人文/自然/主题乐园/工业/红色
    @TableField("address")
    private String address; // 详细地址
    @TableField("longitude")
    private BigDecimal longitude; // 经度
    @TableField("latitude")
    private BigDecimal latitude; // 纬度
    @TableField("open_time")
    private String openTime; // 开放时间
    @TableField("phone")
    private String phone; // 咨询电话
    @TableField("intro")
    private String intro; // 图文介绍
    @TableField("cover_url")
    private String coverUrl; // 封面图
    @TableField("audio_url")
    private String audioUrl; // 语音讲解
    @TableField("audio_duration")
    private Integer audioDuration; // 讲解秒数，不超过180
    @TableField("ticket_mode")
    private Integer ticketMode; // 0免费 1购票
    @TableField("merchant_id")
    private Long merchantId; // 运营商户
    @TableField("status")
    private Integer status; // 0下架 1上架
    @TableField("score")
    private BigDecimal score; // 评分
    @TableField("view_count")
    private Long viewCount; // 浏览量
    @TableField("favorite_count")
    private Integer favoriteCount; // 收藏量
    @TableField("sort_no")
    private Integer sortNo; // 越大越前
    @TableField("hot_score")
    private BigDecimal hotScore; // 热度分
}
