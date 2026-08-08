package com.chr.project.square.fms.his.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.project.square.fms.his.entity.PointsForResultDtsFmsHis;
import com.chr.project.square.fms.his.mapper.PointsForResultDtsFmsHisMapper;
import com.chr.project.square.fms.his.service.PointsForResultDtsFmsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PointsForResultDtsFmsHisServiceImpl  extends BaseServiceImpl<PointsForResultDtsFmsHisMapper, PointsForResultDtsFmsHis> implements PointsForResultDtsFmsHisService {

    @Autowired
    private PointsForResultDtsFmsHisMapper pointsforresultdtsfmshisMapper;

    @Override
    protected PointsForResultDtsFmsHisMapper mapper() {
        return pointsforresultdtsfmshisMapper;
    }

    @Override
    protected PointsForResultDtsFmsHis defaultModel() {
        return new PointsForResultDtsFmsHis();
    }

    @Override
    public Page<PointsForResultDtsFmsHis> getPages(Page<PointsForResultDtsFmsHis> page) {
        DynamicDataSourceContextHolder.setDataSourceID("c-mes-slave-his");
        Page<PointsForResultDtsFmsHis> pages = super.getPages(page);
        DynamicDataSourceContextHolder.removeDataSourceRouterKey();
        return pages;
    }
}
