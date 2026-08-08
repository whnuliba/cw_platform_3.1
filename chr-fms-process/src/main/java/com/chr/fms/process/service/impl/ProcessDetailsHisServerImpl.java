package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.fms.process.entity.ProcessDetailsHis;
import com.chr.fms.process.mapper.ProcessDetailsHisMapper;
import com.chr.fms.process.service.ProcessDetailsHisServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.fms.process.service.impl
 * @ClassName: ProcessDetailsHisServerImpl
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/08/31 09:30
 * @Version: 1.0
 */
@Service
public class ProcessDetailsHisServerImpl extends BaseSerialIdServiceImpl<ProcessDetailsHisMapper, ProcessDetailsHis> implements ProcessDetailsHisServer {

    @Autowired
    private ProcessDetailsHisMapper processDetailsHisMapper;

    @Override
    protected ProcessDetailsHisMapper mapper() {
        return processDetailsHisMapper;
    }

    @Override
    protected ProcessDetailsHis defaultModel() {
        return new ProcessDetailsHis();
    }


    @Override
    public int insertBatch(List<ProcessDetailsHis> list) {
        return 0;
    }

    @Override
    public ProcessDetailsHis selectByFlowDtId(String flowDtId) {
        return processDetailsHisMapper.selectByFlowDtId(flowDtId);
    }
}
