package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.InFlowInfo2FmsHis;
import com.chr.project.square.fms.his.mapper.InFlowInfo2FmsHisMapper;
import com.chr.project.square.fms.his.service.InFlowInfo2FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InFlowInfo2FmsHisServiceImpl extends BaseServiceImpl<InFlowInfo2FmsHisMapper, InFlowInfo2FmsHis> implements InFlowInfo2FmsHisService {

    @Autowired
    private InFlowInfo2FmsHisMapper inflowinfo2Mapper;

    @Override
    protected InFlowInfo2FmsHisMapper mapper() {
        return inflowinfo2Mapper;
    }

    @Override
    protected InFlowInfo2FmsHis defaultModel() {
        return new InFlowInfo2FmsHis();
    }

    @Override
    public Page<InFlowInfo2FmsHis> getPages(Page<InFlowInfo2FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<InFlowInfo2FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
