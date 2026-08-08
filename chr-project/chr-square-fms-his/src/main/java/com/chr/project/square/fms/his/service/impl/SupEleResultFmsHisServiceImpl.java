package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.SupEleResultFmsHis;
import com.chr.project.square.fms.his.mapper.SupEleResultFmsHisMapper;
import com.chr.project.square.fms.his.service.SupEleResultFmsHisService;
import com.chr.project.square.fms.his.util.RequestParamCheck;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SupEleResultFmsHisServiceImpl  extends BaseServiceImpl<SupEleResultFmsHisMapper, SupEleResultFmsHis> implements SupEleResultFmsHisService {

    @Autowired
    private SupEleResultFmsHisMapper supeleresultfmshisMapper;

    @Override
    protected SupEleResultFmsHisMapper mapper() {
        return supeleresultfmshisMapper;
    }

    @Override
    protected SupEleResultFmsHis defaultModel() {
        return new SupEleResultFmsHis();
    }

    @Override
    public Page<SupEleResultFmsHis> getPages(Page<SupEleResultFmsHis> page) {
        SupEleResultFmsHis eleResultFmsHis = page.getRequestData();
        RequestParamCheck.checkParam(eleResultFmsHis.getCellBarCode() ,
                eleResultFmsHis.getPltCode() , eleResultFmsHis.getLotNo() ,
                eleResultFmsHis.getLineId() , eleResultFmsHis.getCellType() ,
                eleResultFmsHis.getBTime() , eleResultFmsHis.getETime() ,
                eleResultFmsHis.getCellState());
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<SupEleResultFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
