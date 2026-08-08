package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseLongServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.entity.InterfaceLog;
import com.chr.project.square.fms.mapper.InterfaceLogMapper;
import com.chr.project.square.fms.service.InterfaceLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * ClassName InterfaceLogServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/9/22 10:26
 */
@Service
public class InterfaceLogServiceImpl extends BaseLongServiceImpl<InterfaceLogMapper, InterfaceLog> implements InterfaceLogService {
    @Autowired
    private InterfaceLogMapper interfaceLogMapper;
    @Override
    protected InterfaceLogMapper mapper() {
        return interfaceLogMapper;
    }

    @Override
    public Page<InterfaceLog> getPages(Page<InterfaceLog> page) {
         DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave");
         Page<InterfaceLog> page1 =  super.getPages(page);
         DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return page1;
    }

    @Override
    protected InterfaceLog defaultModel() {
        return new InterfaceLog();
    }

    @Override
    public int deleteByCreateTime(String time) {
        return interfaceLogMapper.deleteByCreateTime(time);
    }
}
