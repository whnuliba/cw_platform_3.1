package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.CoatingProcessFmsHis;
import com.chr.project.square.fms.his.mapper.CoatingProcessFmsHisMapper;
import com.chr.project.square.fms.his.service.CoatingProcessFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CoatingProcessFmsHisServiceImpl extends BaseServiceImpl<CoatingProcessFmsHisMapper, CoatingProcessFmsHis> implements CoatingProcessFmsHisService {

    @Autowired
    private CoatingProcessFmsHisMapper coatingprocessMapper;

    @Override
    protected CoatingProcessFmsHisMapper mapper() {
        return coatingprocessMapper;
    }

    @Override
    protected CoatingProcessFmsHis defaultModel() {
        return new CoatingProcessFmsHis();
    }

    @Override
    public Page<CoatingProcessFmsHis> getPages(Page<CoatingProcessFmsHis> page) {
        CoatingProcessFmsHis coatingProcessFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(coatingProcessFmsHis.getCellBarCode() ,
                null , coatingProcessFmsHis.getLotNo() ,
                coatingProcessFmsHis.getLineId() , coatingProcessFmsHis.getCellType() ,
                coatingProcessFmsHis.getBTime() , coatingProcessFmsHis.getETime() ,
                coatingProcessFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<CoatingProcessFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}

