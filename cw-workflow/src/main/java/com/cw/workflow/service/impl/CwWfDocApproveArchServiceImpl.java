package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.cw.workflow.mapper.CwWfDocApproveArchMapper;
import com.cw.workflow.model.CwWfDocApproveArch;
import com.cw.workflow.service.CwWfDocApproveArchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: wanghao
 * @Description: CwWfDocApproveArchServiceImpl
 * @Date: Create in 9:11 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfDocApproveArchServiceImpl extends BaseServiceImpl<CwWfDocApproveArchMapper, CwWfDocApproveArch> implements CwWfDocApproveArchService {
    @Autowired
    private CwWfDocApproveArchMapper cwWfDocApproveArchMapper;
    @Override
    protected CwWfDocApproveArchMapper mapper() {
        return cwWfDocApproveArchMapper;
    }
    @Override
    protected CwWfDocApproveArch defaultModel() {
        return new CwWfDocApproveArch();
    }
}
