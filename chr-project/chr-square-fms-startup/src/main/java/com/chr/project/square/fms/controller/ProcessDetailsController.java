package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.ProcessDetails;
import com.chr.project.square.fms.entity.ProcessDetailsTmp;
import com.chr.project.square.fms.service.ProcessDetailsService;
import com.chr.project.square.fms.service.ProcessDetailsTmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wanghao
 * @date 2021/8/26 10:14
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_PROCESS_DETAILS_DATA_ROOT)
public class ProcessDetailsController extends BaseController<ProcessDetailsService, ProcessDetails> {

    @Autowired
    private ProcessDetailsService processDetailsService;


    @Override
    protected ProcessDetailsService service() {
        return processDetailsService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_PID)
    public ResponseEntity<ProcessDetailsTmp> getProcessDts(@RequestBody  Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processDetailsService.selectByFlowDtId(data.getData()));
    }
}
