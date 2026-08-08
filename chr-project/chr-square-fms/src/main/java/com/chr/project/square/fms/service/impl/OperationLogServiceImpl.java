package com.chr.project.square.fms.service.impl;

import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.entity.OperationLogWithBLOBs;
import com.chr.project.square.fms.entity.OrderInfo;
import com.chr.project.square.fms.mapper.OperationLogMapper;
import com.chr.project.square.fms.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperationLogServiceImpl implements OperationLogService {
    @Autowired
    private OperationLogMapper operationLogMapper;
    @Override
    public int save(OperationLogWithBLOBs operationLogWithBLOBs) {
        return operationLogMapper.insert(operationLogWithBLOBs);
    }
    @Override
    public Page<OperationLogWithBLOBs> getPages(Page<OperationLogWithBLOBs> page) {
        List<OperationLogWithBLOBs> logMapperPage = operationLogMapper.getPage(page);
        int total = operationLogMapper.getTotal(page);
        page.setData(logMapperPage);
        page.setTotal(total);
        return page;
    }
}
