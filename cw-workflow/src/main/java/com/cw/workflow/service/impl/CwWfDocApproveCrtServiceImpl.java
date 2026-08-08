package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.cw.workflow.mapper.CwWfDocApproveCrtMapper;
import com.cw.workflow.model.CwWfDocApproveCrt;
import com.cw.workflow.service.CwWfDocApproveCrtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: wanghao
 * @Description: CwWfDocApproveCrtServiceImpl
 * @Date: Create in 9:19 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfDocApproveCrtServiceImpl extends BaseServiceImpl<CwWfDocApproveCrtMapper, CwWfDocApproveCrt> implements CwWfDocApproveCrtService {

    @Autowired
    private CwWfDocApproveCrtMapper cwWfDocApproveCrtMapper;
    @Override
    protected CwWfDocApproveCrtMapper mapper() {
        return cwWfDocApproveCrtMapper;
    }

    @Override
    protected CwWfDocApproveCrt defaultModel() {
        return new CwWfDocApproveCrt();
    }
}
