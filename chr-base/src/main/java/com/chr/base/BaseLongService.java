package com.chr.base;

import com.chr.common.result.Page;

/**
 * ClassName BaseService
 * Description
 * Create by 王浩
 * Date 2021/4/6 9:00
 */
public interface BaseLongService<T>   {
        int save(T record);
        public int edit(T record);
        public int del(Long Id);
        public Page<T> getPages(Page<T> page);
}
