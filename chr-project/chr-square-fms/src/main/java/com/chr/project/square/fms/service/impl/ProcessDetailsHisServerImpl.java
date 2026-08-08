package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.PointsForResult;
import com.chr.project.square.fms.entity.ProcessDetails;
import com.chr.project.square.fms.entity.ProcessDetailsHis;
import com.chr.project.square.fms.mapper.PointsForResultMapper;
import com.chr.project.square.fms.mapper.ProcessDetailsHisMapper;
import com.chr.project.square.fms.service.PointsForResultService;
import com.chr.project.square.fms.service.ProcessDetailsHisServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.fms.service.impl
 * @ClassName: ProcessDetailsHisServerImpl
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/08/31 09:30
 * @Version: 1.0
 */
@Service
public class ProcessDetailsHisServerImpl extends BaseServiceImpl<ProcessDetailsHisMapper, ProcessDetailsHis> implements ProcessDetailsHisServer {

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
