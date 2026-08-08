package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.SupEleResultDtsFmsHis;
import com.chr.project.square.fms.his.mapper.SupEleResultDtsFmsHisMapper;
import com.chr.project.square.fms.his.service.SupEleResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SupEleResultDtsFmsHisServiceImpl  extends BaseServiceImpl<SupEleResultDtsFmsHisMapper, SupEleResultDtsFmsHis> implements SupEleResultDtsFmsHisService {

    @Autowired
    private SupEleResultDtsFmsHisMapper supeleresultdtsfmshisMapper;

    @Override
    protected SupEleResultDtsFmsHisMapper mapper() {
        return supeleresultdtsfmshisMapper;
    }

    @Override
    protected SupEleResultDtsFmsHis defaultModel() {
        return new SupEleResultDtsFmsHis();
    }

    @Override
    public Page<SupEleResultDtsFmsHis> getPages(Page<SupEleResultDtsFmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<SupEleResultDtsFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
