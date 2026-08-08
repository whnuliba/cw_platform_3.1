package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.InFlowInfo3FmsHis;
import com.chr.project.square.fms.his.mapper.InFlowInfo3FmsHisMapper;
import com.chr.project.square.fms.his.service.InFlowInfo3FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InFlowInfo3FmsHisServiceImpl  extends BaseServiceImpl<InFlowInfo3FmsHisMapper, InFlowInfo3FmsHis> implements InFlowInfo3FmsHisService {

    @Autowired
    private InFlowInfo3FmsHisMapper inflowinfo3fmshisMapper;

    @Override
    protected InFlowInfo3FmsHisMapper mapper() {
        return inflowinfo3fmshisMapper;
    }

    @Override
    protected InFlowInfo3FmsHis defaultModel() {
        return new InFlowInfo3FmsHis();
    }

    @Override
    public Page<InFlowInfo3FmsHis> getPages(Page<InFlowInfo3FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<InFlowInfo3FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
