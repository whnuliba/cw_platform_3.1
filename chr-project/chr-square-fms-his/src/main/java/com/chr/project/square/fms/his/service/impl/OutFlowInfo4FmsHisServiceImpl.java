package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.OutFlowInfo4FmsHis;
import com.chr.project.square.fms.his.mapper.OutFlowInfo4FmsHisMapper;
import com.chr.project.square.fms.his.service.OutFlowInfo4FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OutFlowInfo4FmsHisServiceImpl  extends BaseServiceImpl<OutFlowInfo4FmsHisMapper, OutFlowInfo4FmsHis> implements OutFlowInfo4FmsHisService {

    @Autowired
    private OutFlowInfo4FmsHisMapper outflowinfo4fmshisMapper;

    @Override
    protected OutFlowInfo4FmsHisMapper mapper() {
        return outflowinfo4fmshisMapper;
    }

    @Override
    protected OutFlowInfo4FmsHis defaultModel() {
        return new OutFlowInfo4FmsHis();
    }

    @Override
    public Page<OutFlowInfo4FmsHis> getPages(Page<OutFlowInfo4FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<OutFlowInfo4FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
