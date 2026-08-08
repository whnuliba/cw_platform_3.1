package com.chr.fms.process.service.impl;

import com.chr.base.BaseSerialIdServiceImpl;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.fms.process.entity.ProcessDetailsTmp;
import com.chr.fms.process.mapper.ProcessDetailsTmpMapper;
import com.chr.fms.process.service.ProcessDetailsTmpService;
import org.springframework.stereotype.Service;

/**
 * @author wanghao
 * @date 2021/6/22 10:20
 * VERSION 1.0
 */
@Service
public class ProcessDetailsTmpServiceImpl extends BaseSerialIdServiceImpl<ProcessDetailsTmpMapper, ProcessDetailsTmp> implements ProcessDetailsTmpService {
    private final ProcessDetailsTmpMapper processDetailsTmpMapper;

    public ProcessDetailsTmpServiceImpl(ProcessDetailsTmpMapper processDetailsTmpMapper) {
        this.processDetailsTmpMapper = processDetailsTmpMapper;
    }

    @Override
    protected ProcessDetailsTmpMapper mapper() {
        return processDetailsTmpMapper;
    }
    @Override
    protected ProcessDetailsTmp defaultModel() {
        return new ProcessDetailsTmp();
    }

    @Override
    public ProcessDetailsTmp selectByFlowDtId(String flowDtId) {
        return processDetailsTmpMapper.selectByFlowDtId(flowDtId);
    }

    @Override
    public int save(ProcessDetailsTmp processDetailsTmp) {
        if (!StringUtil.isNoneEmpty(processDetailsTmp.getId())
                && StringUtil.isNoneEmpty(processDetailsTmp.getFlowDtId())
                && StringUtil.isNoneEmpty(processDetailsTmp.getProcessId())){
            int i = processDetailsTmpMapper.countByFlowDtIdProcessId(processDetailsTmp.getFlowDtId(), processDetailsTmp.getProcessId());
            if (i > 0)
                throw new BussinessException("已提交，请勿重复操作！");
        }
        return super.save(processDetailsTmp);
    }
}
