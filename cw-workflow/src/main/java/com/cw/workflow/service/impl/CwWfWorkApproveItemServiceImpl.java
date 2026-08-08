package com.cw.workflow.service.impl;

import com.chr.base.BaseServiceImpl;
import com.cw.workflow.mapper.CwWfWorkApproveItemMapper;
import com.cw.workflow.model.CwWfWorkApproveItem;
import com.cw.workflow.service.CwWfWorkApproveItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: wanghao
 * @Description: CwWfWorkApproveItemServiceImpl
 * @Date: Create in 9:24 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class CwWfWorkApproveItemServiceImpl extends BaseServiceImpl<CwWfWorkApproveItemMapper, CwWfWorkApproveItem> implements CwWfWorkApproveItemService {
    @Autowired
    private CwWfWorkApproveItemMapper cwWfWorkApproveItemMapper;
    @Override
    protected CwWfWorkApproveItemMapper mapper() {
        return cwWfWorkApproveItemMapper;
    }

    @Override
    protected CwWfWorkApproveItem defaultModel() {
        return new CwWfWorkApproveItem();
    }
}
