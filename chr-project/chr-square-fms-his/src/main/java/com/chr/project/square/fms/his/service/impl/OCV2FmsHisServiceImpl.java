package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.OCV2FmsHis;
import com.chr.project.square.fms.his.mapper.OCV2FmsHisMapper;
import com.chr.project.square.fms.his.service.OCV2FmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OCV2FmsHisServiceImpl extends BaseServiceImpl<OCV2FmsHisMapper, OCV2FmsHis> implements OCV2FmsHisService {

    @Autowired
    private OCV2FmsHisMapper ocv2Mapper;

    @Override
    protected OCV2FmsHisMapper mapper() {
        return ocv2Mapper;
    }

    @Override
    protected OCV2FmsHis defaultModel() {
        return new OCV2FmsHis();
    }

    @Override
    public Page<OCV2FmsHis> getPages(Page<OCV2FmsHis> page) {
        OCV2FmsHis ocv2FmsHis = page.getRequestData();
        RequestParamCheck.checkParam(ocv2FmsHis.getCellBarCode() ,
                ocv2FmsHis.getTrayCode() , ocv2FmsHis.getLotNo() ,
                ocv2FmsHis.getLineId() , ocv2FmsHis.getCellType() ,
                ocv2FmsHis.getBTime() , ocv2FmsHis.getETime() ,
                ocv2FmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<OCV2FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
