package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.LaserWeldFmsHis;
import com.chr.project.square.fms.his.mapper.LaserWeldFmsHisMapper;
import com.chr.project.square.fms.his.service.LaserWeldFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LaserWeldFmsHisServiceImpl extends BaseServiceImpl<LaserWeldFmsHisMapper, LaserWeldFmsHis> implements LaserWeldFmsHisService {

    @Autowired
    private LaserWeldFmsHisMapper laserweldMapper;

    @Override
    protected LaserWeldFmsHisMapper mapper() {
        return laserweldMapper;
    }

    @Override
    protected LaserWeldFmsHis defaultModel() {
        return new LaserWeldFmsHis();
    }

    @Override
    public Page<LaserWeldFmsHis> getPages(Page<LaserWeldFmsHis> page) {
        LaserWeldFmsHis laserWeldFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(laserWeldFmsHis.getCellBarCode() ,
                null , laserWeldFmsHis.getLotNo() ,
                laserWeldFmsHis.getLineId() , laserWeldFmsHis.getCellType() ,
                laserWeldFmsHis.getBTime() , laserWeldFmsHis.getETime() ,
                laserWeldFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<LaserWeldFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
