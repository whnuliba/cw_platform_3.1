package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.HeCheckProcessFmsHis;
import com.chr.project.square.fms.his.mapper.HeCheckProcessFmsHisMapper;
import com.chr.project.square.fms.his.service.HeCheckProcessFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HeCheckProcessFmsHisServiceImpl extends BaseServiceImpl<HeCheckProcessFmsHisMapper, HeCheckProcessFmsHis> implements HeCheckProcessFmsHisService {

    @Autowired
    private HeCheckProcessFmsHisMapper hecheckprocessMapper;

    @Override
    protected HeCheckProcessFmsHisMapper mapper() {
        return hecheckprocessMapper;
    }

    @Override
    protected HeCheckProcessFmsHis defaultModel() {
        return new HeCheckProcessFmsHis();
    }

    @Override
    public Page<HeCheckProcessFmsHis> getPages(Page<HeCheckProcessFmsHis> page) {
        HeCheckProcessFmsHis heCheckProcessFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(heCheckProcessFmsHis.getCellBarCode() ,
                null , heCheckProcessFmsHis.getLotNo() ,
                heCheckProcessFmsHis.getLineId() , heCheckProcessFmsHis.getCellType() ,
                heCheckProcessFmsHis.getBTime() , heCheckProcessFmsHis.getETime() ,
                heCheckProcessFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<HeCheckProcessFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
