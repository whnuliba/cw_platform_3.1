package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.InFlowInfo5FmsHis;
import com.chr.project.square.fms.his.mapper.InFlowInfo5FmsHisMapper;
import com.chr.project.square.fms.his.service.InFlowInfo5FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InFlowInfo5FmsHisServiceImpl  extends BaseServiceImpl<InFlowInfo5FmsHisMapper, InFlowInfo5FmsHis> implements InFlowInfo5FmsHisService {

    @Autowired
    private InFlowInfo5FmsHisMapper inflowinfo5fmshisMapper;

    @Override
    protected InFlowInfo5FmsHisMapper mapper() {
        return inflowinfo5fmshisMapper;
    }

    @Override
    protected InFlowInfo5FmsHis defaultModel() {
        return new InFlowInfo5FmsHis();
    }

    @Override
    public Page<InFlowInfo5FmsHis> getPages(Page<InFlowInfo5FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<InFlowInfo5FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
