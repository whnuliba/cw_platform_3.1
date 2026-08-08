package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.OutFlowInfo3FmsHis;
import com.chr.project.square.fms.his.mapper.OutFlowInfo3FmsHisMapper;
import com.chr.project.square.fms.his.service.OutFlowInfo3FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OutFlowInfo3FmsHisServiceImpl  extends BaseServiceImpl<OutFlowInfo3FmsHisMapper, OutFlowInfo3FmsHis> implements OutFlowInfo3FmsHisService {

    @Autowired
    private OutFlowInfo3FmsHisMapper outflowinfo3fmshisMapper;

    @Override
    protected OutFlowInfo3FmsHisMapper mapper() {
        return outflowinfo3fmshisMapper;
    }

    @Override
    protected OutFlowInfo3FmsHis defaultModel() {
        return new OutFlowInfo3FmsHis();
    }

    @Override
    public Page<OutFlowInfo3FmsHis> getPages(Page<OutFlowInfo3FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<OutFlowInfo3FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
