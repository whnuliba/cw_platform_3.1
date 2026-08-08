package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.dto.ChargeProcessDto;
import com.chr.project.square.fms.entity.ChargeProcess;
import com.chr.project.square.fms.mapper.CellFlowMappingMapper;
import com.chr.project.square.fms.mapper.CellUploadMapper;
import com.chr.project.square.fms.mapper.ChargeProcessMapper;
import com.chr.project.square.fms.service.CellFlowTrackService;
import com.chr.project.square.fms.service.ChargeProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChargeProcessServiceImpl extends BaseServiceImpl<ChargeProcessMapper, ChargeProcess> implements ChargeProcessService {

    @Autowired
    private ChargeProcessMapper chargeProcessMapper;
    @Override
    protected ChargeProcessMapper mapper() {
        return chargeProcessMapper;
    }
    @Autowired
    private CellUploadMapper cellUploadMapper;
    @Autowired
    private CellFlowMappingMapper cellFlowMappingMapper;

    @Autowired
    private CellFlowTrackService cellFlowTrackService;
    @Override
    protected ChargeProcess defaultModel() {
        return new ChargeProcess();
    }

    @Override
    public Page<ChargeProcess> getChargeProcess(Page<ChargeProcessDto> page) {
        if(page.getRequestData()==null)
            page.setRequestData(new ChargeProcessDto());
        List<ChargeProcess> lst =mapper().getChargeProcess(page);
        int count = mapper().getChargeProcessTotal(page);
        return Page.getPage(lst,count);
    }

}