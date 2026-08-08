package com.chr.project.square.fms.service;

import com.chr.common.result.Page;
import com.chr.project.square.fms.entity.OperationLogWithBLOBs;
import com.chr.project.square.fms.entity.OrderInfo;

public interface OperationLogService {
    int save(OperationLogWithBLOBs operationLogWithBLOBs);
    Page<OperationLogWithBLOBs> getPages(Page<OperationLogWithBLOBs> page);
}
