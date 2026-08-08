package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.ChargeResultFmsHis;
import com.chr.project.square.fms.his.mapper.ChargeResultFmsHisMapper;
import com.chr.project.square.fms.his.service.ChargeResultFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChargeResultFmsHisServiceImpl extends BaseServiceImpl<ChargeResultFmsHisMapper, ChargeResultFmsHis> implements ChargeResultFmsHisService {

    @Autowired
    private ChargeResultFmsHisMapper chargeresultMapper;

    @Override
    protected ChargeResultFmsHisMapper mapper() {
        return chargeresultMapper;
    }

    @Override
    protected ChargeResultFmsHis defaultModel() {
        return new ChargeResultFmsHis();
    }

    @Override
    public Page<ChargeResultFmsHis> getPages(Page<ChargeResultFmsHis> page) {
        ChargeResultFmsHis chargeResultFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(chargeResultFmsHis.getCellBarCode() ,
                chargeResultFmsHis.getPltCode() , chargeResultFmsHis.getLotNo() ,
                chargeResultFmsHis.getLineId() , chargeResultFmsHis.getCellType() ,
                chargeResultFmsHis.getBTime() , chargeResultFmsHis.getETime() ,
                chargeResultFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<ChargeResultFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }


}
