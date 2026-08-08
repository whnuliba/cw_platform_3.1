package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.OCV1FmsHis;
import com.chr.project.square.fms.his.mapper.OCV1FmsHisMapper;
import com.chr.project.square.fms.his.service.OCV1FmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OCV1FmsHisServiceImpl extends BaseServiceImpl<OCV1FmsHisMapper, OCV1FmsHis> implements OCV1FmsHisService {

    @Autowired
    private OCV1FmsHisMapper ocv1Mapper;

    @Override
    protected OCV1FmsHisMapper mapper() {
        return ocv1Mapper;
    }

    @Override
    protected OCV1FmsHis defaultModel() {
        return new OCV1FmsHis();
    }

    @Override
    public Page<OCV1FmsHis> getPages(Page<OCV1FmsHis> page) {
        OCV1FmsHis ocv1FmsHis = page.getRequestData();
        RequestParamCheck.checkParam(ocv1FmsHis.getCellBarCode() ,
                ocv1FmsHis.getTrayCode() , ocv1FmsHis.getLotNo() ,
                ocv1FmsHis.getLineId() , ocv1FmsHis.getCellType() ,
                ocv1FmsHis.getBTime() , ocv1FmsHis.getETime() ,
                ocv1FmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<OCV1FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
