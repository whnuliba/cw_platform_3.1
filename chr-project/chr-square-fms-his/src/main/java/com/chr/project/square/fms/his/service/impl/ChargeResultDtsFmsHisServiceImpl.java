package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.ChargeResultDtsFmsHis;
import com.chr.project.square.fms.his.mapper.ChargeResultDtsFmsHisMapper;
import com.chr.project.square.fms.his.service.ChargeResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChargeResultDtsFmsHisServiceImpl extends BaseServiceImpl<ChargeResultDtsFmsHisMapper, ChargeResultDtsFmsHis> implements ChargeResultDtsFmsHisService {

    @Autowired
    private ChargeResultDtsFmsHisMapper chargeresultdtsMapper;

    @Override
    protected ChargeResultDtsFmsHisMapper mapper() {
        return chargeresultdtsMapper;
    }

    @Override
    protected ChargeResultDtsFmsHis defaultModel() {
        return new ChargeResultDtsFmsHis();
    }

    @Override
    public Page<ChargeResultDtsFmsHis> getPages(Page<ChargeResultDtsFmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<ChargeResultDtsFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
