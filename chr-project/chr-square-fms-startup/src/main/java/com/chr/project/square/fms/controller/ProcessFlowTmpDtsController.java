package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.ChangeProcessFlowSortDto;
import com.chr.project.square.fms.entity.ProcessFlowDetails;
import com.chr.project.square.fms.entity.ProcessFlowDetailsTmp;
import com.chr.project.square.fms.pojo.SkipProcessPo;
import com.chr.project.square.fms.service.ProcessFlowDetailsService;
import com.chr.project.square.fms.service.ProcessFlowDetailsTmpService;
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
@RequestMapping(FmsUrlConstant.FMS_URL_PROCESS_TMP_FLOW_DTS_DATA_ROOT)
public class ProcessFlowTmpDtsController extends BaseController<ProcessFlowDetailsTmpService, ProcessFlowDetailsTmp> {
    @Autowired
    private ProcessFlowDetailsTmpService processFlowDetailsService;
    @Override
    protected ProcessFlowDetailsTmpService service() {
        return processFlowDetailsService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_PID)
    public ResponseEntity queryProcessFlowDtsByProcessId(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return  ResponseEntity.success(processFlowDetailsService.queryProcessFlowDtsByProcessId(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_MXT)
    public ResponseEntity queryFlowDtsMaxSortByProcessId(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return  ResponseEntity.success(processFlowDetailsService.queryFlowDtsMaxSortByProcessId(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_RELOAD_SRT)
    public ResponseEntity reloadFlowSort(@RequestBody Request<List<ChangeProcessFlowSortDto>> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processFlowDetailsService.reloadFlowSort(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_SKIP)
    public ResponseEntity skipProcess(@RequestBody Request<SkipProcessPo> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processFlowDetailsService.updateSkipProcessByIdAndState(data.getData()));
    }
}
