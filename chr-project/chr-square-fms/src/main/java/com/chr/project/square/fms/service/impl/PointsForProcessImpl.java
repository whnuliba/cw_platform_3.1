package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.PointsForProcessDto;
import com.chr.project.square.fms.entity.PointsForProcess;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.PointsForProcessMapper;
import com.chr.project.square.fms.service.CellFlowTrackService;
import com.chr.project.square.fms.service.PointsForProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class PointsForProcessImpl extends BaseServiceImpl<PointsForProcessMapper, PointsForProcess> implements PointsForProcessService {

    @Autowired
    private PointsForProcessMapper pointsForProcessMapper;
    @Override
    protected PointsForProcessMapper mapper() {
        return pointsForProcessMapper;
    }
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private CellFlowMappingMapper cellFlowMappingMapper;

    @Autowired
    private CellFlowTrackService cellFlowTrackService;
    @Override
    protected PointsForProcess defaultModel() {
        return new PointsForProcess();
    }

    @Override
    public Page<PointsForProcess> getPointsForProcess(Page<PointsForProcessDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new PointsForProcessDto());
        List<PointsForProcess> lst =mapper().getPointsForProcess(page);
        int count = mapper().getPointsForProcessTotal(page);
        return Page.getPage(lst,count);
    }

}