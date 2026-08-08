package com.chr.fms.process.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.entity.ProcessFlowDetailsHis;
import com.chr.fms.process.service.ProcessFlowDetailsHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wanghao
 * @date 2021/6/22 10:55
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_HIS_DATA_ROOT)
public class ProcessFlowDtsHisController extends BaseController<ProcessFlowDetailsHisService, ProcessFlowDetailsHis> {
    @Autowired
    private ProcessFlowDetailsHisService processFlowDetailsHisService;
    @Override
    protected ProcessFlowDetailsHisService service() {
        return processFlowDetailsHisService;
    }
    @PostMapping(FmsProcessUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_PID)
    public ResponseEntity queryProcessFlowDtsByProcessId(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return  ResponseEntity.success(processFlowDetailsHisService.queryProcessFlowDtsByProcessId(data.getData()));
    }
    @PostMapping(FmsProcessUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_MXT)
    public ResponseEntity queryFlowDtsMaxSortByProcessId(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return  ResponseEntity.success(processFlowDetailsHisService.queryFlowDtsMaxSortByProcessId(data.getData()));
    }
}
