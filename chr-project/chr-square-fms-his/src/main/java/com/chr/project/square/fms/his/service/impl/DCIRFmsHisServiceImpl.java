package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.DCIRFmsHis;
import com.chr.project.square.fms.his.mapper.DCIRFmsHisMapper;
import com.chr.project.square.fms.his.service.DCIRFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DCIRFmsHisServiceImpl extends BaseServiceImpl<DCIRFmsHisMapper, DCIRFmsHis> implements DCIRFmsHisService {

    @Autowired
    private DCIRFmsHisMapper dcirMapper;

    @Override
    protected DCIRFmsHisMapper mapper() {
        return dcirMapper;
    }

    @Override
    protected DCIRFmsHis defaultModel() {
        return new DCIRFmsHis();
    }

    @Override
    public Page<DCIRFmsHis> getPages(Page<DCIRFmsHis> page) {
        DCIRFmsHis dcirFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(dcirFmsHis.getCellBarCode() ,
                dcirFmsHis.getTrayCode() , dcirFmsHis.getLotNo() ,
                dcirFmsHis.getLineId() , dcirFmsHis.getCellType() ,
                dcirFmsHis.getBTime() , dcirFmsHis.getETime() ,
                dcirFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<DCIRFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
