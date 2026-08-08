package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.OutFlowInfo1FmsHis;
import com.chr.project.square.fms.his.mapper.OutFlowInfo1FmsHisMapper;
import com.chr.project.square.fms.his.service.OutFlowInfo1FmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OutFlowInfo1FmsHisServiceImpl  extends BaseServiceImpl<OutFlowInfo1FmsHisMapper, OutFlowInfo1FmsHis> implements OutFlowInfo1FmsHisService {

    @Autowired
    private OutFlowInfo1FmsHisMapper outflowinfo1fmshisMapper;

    @Override
    protected OutFlowInfo1FmsHisMapper mapper() {
        return outflowinfo1fmshisMapper;
    }

    @Override
    protected OutFlowInfo1FmsHis defaultModel() {
        return new OutFlowInfo1FmsHis();
    }

    @Override
    public Page<OutFlowInfo1FmsHis> getPages(Page<OutFlowInfo1FmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<OutFlowInfo1FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
