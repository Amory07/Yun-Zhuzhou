package com.zhuzhou.yun.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 活动票种（厂BA / 湘超） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zz_event_ticket")
public class ZzEventTicket {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("event_id")
    private Long eventId;
    @TableField("ticket_name")
    private String ticketName;
    @TableField("price")
    private BigDecimal price;
    @TableField("original_price")
    private BigDecimal originalPrice;
    @TableField("capacity")
    private Integer capacity;
    @TableField("sold_count")
    private Integer soldCount;
    @TableField("status")
    private Integer status;
    @TableField("create_time")
    private LocalDateTime createTime;
    @TableField("update_time")
    private LocalDateTime updateTime;
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
