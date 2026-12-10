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
import java.time.LocalTime;

/** zz_time_slot 实体（由工具生成） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_time_slot")
public class ZzTimeSlot {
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
    @TableField("spot_id")
    private Long spotId; // 景点ID
    @TableField("slot_date")
    private LocalDate slotDate; // 游玩日期
    @TableField("start_time")
    private LocalTime startTime; // 开始时间
    @TableField("end_time")
    private LocalTime endTime; // 结束时间
    @TableField("capacity")
    private Integer capacity; // 容量1-5000
    @TableField("sold_count")
    private Integer soldCount; // 已售数量
    @TableField("version")
    private Integer version; // 乐观锁
    @TableField("status")
    private Integer status; // 0停售 1在售
}
