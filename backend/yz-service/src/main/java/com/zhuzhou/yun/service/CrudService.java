package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuzhou.yun.common.AppConstants;
import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.common.PageResult;
import com.zhuzhou.yun.domain.dto.Dtos;

/** 通用 CRUD 基类：37+ 张表的增删改查统一走 MyBatis-Plus 逻辑删除。 */
public abstract class CrudService<T, M extends BaseMapper<T>> {
    protected abstract M mapper();

    public PageResult<T> page(Dtos.PageQuery q, Wrapper<T> wrapper) {
        int num = q.getPageNum() == null ? 1 : q.getPageNum();
        int size = q.getPageSize() == null ? AppConstants.PAGE_SIZE_DEFAULT : q.getPageSize();
        size = Math.min(size, AppConstants.PAGE_SIZE_MAX);
        return PageResult.of(mapper().selectPage(new Page<>(num, size), wrapper));
    }

    public T get(Long id) {
        T entity = mapper().selectById(id);
        if (entity == null) throw new BizException(ErrorCode.PARAM_INVALID, "记录不存在");
        return entity;
    }

    public void save(T entity) { mapper().insert(entity); }

    public void update(T entity) { mapper().updateById(entity); }

    public void delete(Long id) { mapper().deleteById(id); }
}
