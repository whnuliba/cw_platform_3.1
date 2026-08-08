package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.InFlowInfo4FmsHis;
import com.chr.project.square.fms.his.mapper.InFlowInfo4FmsHisMapper;
import com.chr.project.square.fms.his.service.InFlowInfo4FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InFlowInfo4FmsHisServiceImpl  extends BaseServiceImpl<InFlowInfo4FmsHisMapper, InFlowInfo4FmsHis> implements InFlowInfo4FmsHisService {

    @Autowired
    private InFlowInfo4FmsHisMapper inflowinfo4fmshisMapper;

    @Override
    protected InFlowInfo4FmsHisMapper mapper() {
        return inflowinfo4fmshisMapper;
    }

    @Override
    protected InFlowInfo4FmsHis defaultModel() {
        return new InFlowInfo4FmsHis();
    }

    @Override
    public Page<InFlowInfo4FmsHis> getPages(Page<InFlowInfo4FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<InFlowInfo4FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
