package com.zhuzhou.yun.domain.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/** 库存乐观锁：带 version 与 sold_count 上限判断，影响行数为 0 时回滚 Redis。 */
@Mapper
public interface StockMapper {
    /**
     * 乐观锁扣减：version 条件由同一条 UPDATE 中的子查询读取当前值，
     * 避免事务 REPEATABLE READ 快照导致读到过期 version。
     */
    @Update("UPDATE zz_time_slot SET sold_count = sold_count + #{quantity}, version = version + 1 " +
            "WHERE id = #{slotId} AND deleted = 0 AND status = 1 " +
            "AND sold_count + #{quantity} <= capacity " +
            "AND version = (SELECT v FROM (SELECT version AS v FROM zz_time_slot WHERE id = #{slotId}) AS cur)")
    int deduct(@Param("slotId") Long slotId, @Param("quantity") int quantity, @Param("version") int version);

    @Update("UPDATE zz_time_slot SET sold_count = GREATEST(0, sold_count - #{quantity}), version = version + 1 " +
            "WHERE id = #{slotId} AND deleted = 0")
    int rollback(@Param("slotId") Long slotId, @Param("quantity") int quantity);
}
