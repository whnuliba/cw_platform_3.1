package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.cw.workflow.mapper.CwWfWorkNodeGatherMapper;
import com.cw.workflow.model.CwWfWorkNodeGather;
import com.cw.workflow.service.CwWfWorkNodeGatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeGatherServiceImpl
 * @Date: Create in 9:27 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfWorkNodeGatherServiceImpl extends BaseServiceImpl<CwWfWorkNodeGatherMapper, CwWfWorkNodeGather> implements CwWfWorkNodeGatherService {

    @Autowired
    private CwWfWorkNodeGatherMapper cwWfWorkNodeGatherMapper;
   @Override
    protected CwWfWorkNodeGatherMapper mapper() {
        return cwWfWorkNodeGatherMapper;
    }

    @Override
    protected CwWfWorkNodeGather defaultModel() {
        return new CwWfWorkNodeGather();
    }
}
