package com.chr.project.square.fms.service.impl;

import com.chr.base.BaseServiceImpl;
import com.chr.project.square.fms.entity.BusinessApprovalToDo;
import com.chr.project.square.fms.mapper.BusinessApprovalToDoMapper;
import com.chr.project.square.fms.service.BusinessApprovalToDoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wanghao
 * @date 2021/8/26 16:36
 * VERSION 1.0
 */
@Service
public class BusinessApprovalToDoServiceImpl  extends BaseServiceImpl<BusinessApprovalToDoMapper, BusinessApprovalToDo> implements BusinessApprovalToDoService {

    @Autowired
    private BusinessApprovalToDoMapper businessApprovalToDoMapper;
    @Override
    protected BusinessApprovalToDoMapper mapper() {
        return businessApprovalToDoMapper;
    }

    @Override
    protected BusinessApprovalToDo defaultModel() {
        return new BusinessApprovalToDo();
    }

    @Override
    public int updateToDoState(String id, Integer status, Integer state) {
        return businessApprovalToDoMapper.updateToDoState(id,status,state);
    }
}
