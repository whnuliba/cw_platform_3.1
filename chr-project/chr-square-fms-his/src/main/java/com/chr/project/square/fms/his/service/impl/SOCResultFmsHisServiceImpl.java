package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.SOCResultFmsHis;
import com.chr.project.square.fms.his.mapper.SOCResultFmsHisMapper;
import com.chr.project.square.fms.his.service.SOCResultFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SOCResultFmsHisServiceImpl  extends BaseServiceImpl<SOCResultFmsHisMapper, SOCResultFmsHis> implements SOCResultFmsHisService {

    @Autowired
    private SOCResultFmsHisMapper socresultfmshisMapper;

    @Override
    protected SOCResultFmsHisMapper mapper() {
        return socresultfmshisMapper;
    }

    @Override
    protected SOCResultFmsHis defaultModel() {
        return new SOCResultFmsHis();
    }

    @Override
    public Page<SOCResultFmsHis> getPages(Page<SOCResultFmsHis> page) {
        SOCResultFmsHis socResultFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(socResultFmsHis.getCellBarCode() ,
                socResultFmsHis.getTrayCode() , socResultFmsHis.getLotNo() ,
                socResultFmsHis.getLineId() , socResultFmsHis.getCellType() ,
                socResultFmsHis.getBTime() , socResultFmsHis.getETime() ,
                socResultFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<SOCResultFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
