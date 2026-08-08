package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.cw.workflow.mapper.CwWfWorkNodeConditionMapper;
import com.cw.workflow.model.CwWfWorkNodeCondition;
import com.cw.workflow.service.CwWfWorkNodeConditionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeConditionServiceImpl
 * @Date: Create in 9:26 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfWorkNodeConditionServiceImpl extends BaseServiceImpl<CwWfWorkNodeConditionMapper, CwWfWorkNodeCondition> implements CwWfWorkNodeConditionService {
    @Autowired
    private CwWfWorkNodeConditionMapper cwWfWorkNodeConditionMapper;
    @Override
    protected CwWfWorkNodeConditionMapper mapper() {
        return cwWfWorkNodeConditionMapper;
    }
    @Override
    protected CwWfWorkNodeCondition defaultModel() {
        return new CwWfWorkNodeCondition();
    }
}
