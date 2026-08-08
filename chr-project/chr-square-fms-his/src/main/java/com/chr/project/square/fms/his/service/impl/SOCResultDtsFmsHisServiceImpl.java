package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.SOCResultDtsFmsHis;
import com.chr.project.square.fms.his.mapper.SOCResultDtsFmsHisMapper;
import com.chr.project.square.fms.his.service.SOCResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SOCResultDtsFmsHisServiceImpl  extends BaseServiceImpl<SOCResultDtsFmsHisMapper, SOCResultDtsFmsHis> implements SOCResultDtsFmsHisService {

    @Autowired
    private SOCResultDtsFmsHisMapper socresultdtsfmshisMapper;

    @Override
    protected SOCResultDtsFmsHisMapper mapper() {
        return socresultdtsfmshisMapper;
    }

    @Override
    protected SOCResultDtsFmsHis defaultModel() {
        return new SOCResultDtsFmsHis();
    }

    @Override
    public Page<SOCResultDtsFmsHis> getPages(Page<SOCResultDtsFmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<SOCResultDtsFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
