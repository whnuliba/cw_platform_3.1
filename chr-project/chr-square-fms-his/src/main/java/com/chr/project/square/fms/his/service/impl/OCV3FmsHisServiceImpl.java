package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.OCV3FmsHis;
import com.chr.project.square.fms.his.mapper.OCV3FmsHisMapper;
import com.chr.project.square.fms.his.service.OCV3FmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OCV3FmsHisServiceImpl  extends BaseServiceImpl<OCV3FmsHisMapper, OCV3FmsHis> implements OCV3FmsHisService {

    @Autowired
    private OCV3FmsHisMapper ocv3fmshisMapper;

    @Override
    protected OCV3FmsHisMapper mapper() {
        return ocv3fmshisMapper;
    }

    @Override
    protected OCV3FmsHis defaultModel() {
        return new OCV3FmsHis();
    }

    @Override
    public Page<OCV3FmsHis> getPages(Page<OCV3FmsHis> page) {
        OCV3FmsHis ocv3FmsHis = page.getRequestData();
        RequestParamCheck.checkParam(ocv3FmsHis.getCellBarCode() ,
                ocv3FmsHis.getTrayCode() , ocv3FmsHis.getLotNo() ,
                ocv3FmsHis.getLineId() , ocv3FmsHis.getCellType() ,
                ocv3FmsHis.getBTime() , ocv3FmsHis.getETime() ,
                ocv3FmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<OCV3FmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
