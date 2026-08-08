package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.OutFlowInfo2FmsHis;
import com.chr.project.square.fms.his.mapper.OutFlowInfo2FmsHisMapper;
import com.chr.project.square.fms.his.service.OutFlowInfo2FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OutFlowInfo2FmsHisServiceImpl  extends BaseServiceImpl<OutFlowInfo2FmsHisMapper, OutFlowInfo2FmsHis> implements OutFlowInfo2FmsHisService {

    @Autowired
    private OutFlowInfo2FmsHisMapper outflowinfo2fmshisMapper;

    @Override
    protected OutFlowInfo2FmsHisMapper mapper() {
        return outflowinfo2fmshisMapper;
    }

    @Override
    protected OutFlowInfo2FmsHis defaultModel() {
        return new OutFlowInfo2FmsHis();
    }

    @Override
    public Page<OutFlowInfo2FmsHis> getPages(Page<OutFlowInfo2FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<OutFlowInfo2FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
