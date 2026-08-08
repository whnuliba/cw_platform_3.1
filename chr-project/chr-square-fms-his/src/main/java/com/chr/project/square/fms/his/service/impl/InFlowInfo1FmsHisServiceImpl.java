package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.InFlowInfo1FmsHis;
import com.chr.project.square.fms.his.mapper.InFlowInfo1FmsHisMapper;
import com.chr.project.square.fms.his.service.InFlowInfo1FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InFlowInfo1FmsHisServiceImpl extends BaseServiceImpl<InFlowInfo1FmsHisMapper, InFlowInfo1FmsHis> implements InFlowInfo1FmsHisService {

    @Autowired
    private InFlowInfo1FmsHisMapper inflowinfo1Mapper;

    @Override
    protected InFlowInfo1FmsHisMapper mapper() {
        return inflowinfo1Mapper;
    }

    @Override
    protected InFlowInfo1FmsHis defaultModel() {
        return new InFlowInfo1FmsHis();
    }

    @Override
    public Page<InFlowInfo1FmsHis> getPages(Page<InFlowInfo1FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<InFlowInfo1FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
