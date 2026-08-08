package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.UrlConstant;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.OperationLogWithBLOBs;
import com.chr.project.square.fms.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.RequestEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_OPERATION_LOG_ROOT)
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @RequestMapping(UrlConstant.Route.ROUTE_LIST)
    public ResponseEntity getPage(@RequestBody Page<OperationLogWithBLOBs> page){
        return ResponseEntity.success(operationLogService.getPages(page));
    }

}
