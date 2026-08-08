package com.chr.fms.process.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.entity.ProcessDetails;
import com.chr.fms.process.entity.ProcessDetailsTmp;
import com.chr.fms.process.service.ProcessDetailsService;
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
@RequestMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_DETAILS_DATA_ROOT)
public class ProcessDetailsController extends BaseController<ProcessDetailsService, ProcessDetails> {

    @Autowired
    private ProcessDetailsService processDetailsService;


    @Override
    protected ProcessDetailsService service() {
        return processDetailsService;
    }
    @PostMapping(FmsProcessUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_PID)
    public ResponseEntity<ProcessDetailsTmp> getProcessDts(@RequestBody  Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processDetailsService.selectByFlowDtId(data.getData()));
    }
}
