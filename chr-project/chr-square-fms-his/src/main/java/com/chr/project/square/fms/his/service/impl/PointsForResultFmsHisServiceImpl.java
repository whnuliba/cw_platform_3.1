package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.PointsForResultFmsHis;
import com.chr.project.square.fms.his.mapper.PointsForResultFmsHisMapper;
import com.chr.project.square.fms.his.service.PointsForResultFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PointsForResultFmsHisServiceImpl  extends BaseServiceImpl<PointsForResultFmsHisMapper, PointsForResultFmsHis> implements PointsForResultFmsHisService {

    @Autowired
    private PointsForResultFmsHisMapper pointsforresultfmshisMapper;

    @Override
    protected PointsForResultFmsHisMapper mapper() {
        return pointsforresultfmshisMapper;
    }

    @Override
    protected PointsForResultFmsHis defaultModel() {
        return new PointsForResultFmsHis();
    }

    @Override
    public Page<PointsForResultFmsHis> getPages(Page<PointsForResultFmsHis> page) {
        PointsForResultFmsHis forResultFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(forResultFmsHis.getCellBarCode() ,
                forResultFmsHis.getPltCode() , forResultFmsHis.getLotNo() ,
                forResultFmsHis.getLineId() , forResultFmsHis.getCellType() ,
                forResultFmsHis.getBTime() , forResultFmsHis.getETime() ,
                forResultFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<PointsForResultFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
