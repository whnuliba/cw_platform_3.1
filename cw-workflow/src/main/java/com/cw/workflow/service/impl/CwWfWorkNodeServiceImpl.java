package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.cw.workflow.mapper.CwWfWorkNodeMapper;
import com.cw.workflow.model.CwWfWorkNode;
import com.cw.workflow.service.CwWfWorkNodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: wanghao
 * @Description: CwWfWorkNodeServiceImpl
 * @Date: Create in 9:30 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfWorkNodeServiceImpl extends BaseServiceImpl<CwWfWorkNodeMapper, CwWfWorkNode> implements CwWfWorkNodeService {
    @Autowired
    private CwWfWorkNodeMapper cwWfWorkNodeMapper;
    @Override
    protected CwWfWorkNodeMapper mapper() {
        return cwWfWorkNodeMapper;
    }

    @Override
    protected CwWfWorkNode defaultModel() {
        return new CwWfWorkNode();
    }
}
