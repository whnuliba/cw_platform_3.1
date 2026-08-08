package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.TwoLiquidProcessFmsHis;
import com.chr.project.square.fms.his.mapper.TwoLiquidProcessFmsHisMapper;
import com.chr.project.square.fms.his.service.TwoLiquidProcessFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TwoLiquidProcessFmsHisServiceImpl  extends BaseServiceImpl<TwoLiquidProcessFmsHisMapper, TwoLiquidProcessFmsHis> implements TwoLiquidProcessFmsHisService {

    @Autowired
    private TwoLiquidProcessFmsHisMapper twoliquidprocessfmshisMapper;

    @Override
    protected TwoLiquidProcessFmsHisMapper mapper() {
        return twoliquidprocessfmshisMapper;
    }

    @Override
    protected TwoLiquidProcessFmsHis defaultModel() {
        return new TwoLiquidProcessFmsHis();
    }

    @Override
    public Page<TwoLiquidProcessFmsHis> getPages(Page<TwoLiquidProcessFmsHis> page) {
        TwoLiquidProcessFmsHis twoLiquidProcessFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(twoLiquidProcessFmsHis.getCellBarCode() ,
                null , twoLiquidProcessFmsHis.getLotNo() ,
                twoLiquidProcessFmsHis.getLineId() , twoLiquidProcessFmsHis.getCellType() ,
                twoLiquidProcessFmsHis.getBTime() , twoLiquidProcessFmsHis.getETime() ,
                twoLiquidProcessFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<TwoLiquidProcessFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
