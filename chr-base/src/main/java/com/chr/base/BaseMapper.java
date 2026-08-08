package com.chr.base;

import com.chr.common.result.Page;

import java.util.List;

/**
 * ClassName BaseMapper
 * Description
 * Create by 王浩
 * Date 2021/4/6 8:08
 */
public interface BaseMapper<T> {
    List<T> getPage(Page<T> data);
    int getTotal(Page<T> data);
    int updateByPrimaryKeySelective(T record);
    int deleteByPrimaryKey(String id);
    int insert(T record);
    int insertSelective(T record);
    T selectByPrimaryKey(String id);
    int updateByPrimaryKey(T record);
}
