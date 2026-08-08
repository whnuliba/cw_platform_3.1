package com.chr.fms.process.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.dto.ChangeProcessFlowSortDto;
import com.chr.fms.process.entity.ProcessFlowDetails;
import com.chr.fms.process.service.ProcessFlowDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:55
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT)
public class ProcessFlowDtsController extends BaseController<ProcessFlowDetailsService, ProcessFlowDetails> {
    @Autowired
    private ProcessFlowDetailsService processFlowDetailsService;
    @Override
    protected ProcessFlowDetailsService service() {
        return processFlowDetailsService;
    }
    @PostMapping(FmsProcessUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_PID)
    public ResponseEntity queryProcessFlowDtsByProcessId(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return  ResponseEntity.success(processFlowDetailsService.queryProcessFlowDtsByProcessId(data.getData()));
    }
    @PostMapping(FmsProcessUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_MXT)
    public ResponseEntity queryFlowDtsMaxSortByProcessId(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return  ResponseEntity.success(processFlowDetailsService.queryFlowDtsMaxSortByProcessId(data.getData()));
    }
    @PostMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_FLOW_RELOAD_SRT)
    public ResponseEntity reloadFlowSort(@RequestBody Request<List<ChangeProcessFlowSortDto>> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processFlowDetailsService.reloadFlowSort(data.getData()));
    }
}
