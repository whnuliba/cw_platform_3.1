package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.AgreeProcessApprovalDto;
import com.chr.project.square.fms.dto.BizApprovalUserDto;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.entity.ProcessFlowTmp;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.fms.service.ProcessFlowTmpService;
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
@RequestMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_TMP_DATA_ROOT)
public class ProcessFlowTmpController extends BaseController<ProcessFlowTmpService, ProcessFlowTmp> {
    @Autowired
    private ProcessFlowService processFlowService;

    @Autowired
    private ProcessFlowTmpService processFlowTmpService;
    @Override
    protected ProcessFlowTmpService service() {
        return processFlowTmpService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_DATA_ROOT_ADD)
    public ResponseEntity saveFlow(@RequestBody Request<ProcessFlowTmp> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return  ResponseEntity.success(processFlowTmpService.saveFlow(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_DATA_ROOT_SUBMIT_APPR)
    public ResponseEntity submitProcessFlow(@RequestBody Request<BizApprovalUserDto> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result rs = processFlowTmpService.submitProcessApproval(data.getData());
        if(!rs.isSuccess())
            return ResponseEntity.error(rs.getMessage());
        return ResponseEntity.success(rs.getData());
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_PROCESS_FLOW_DATA_ROOT_GET_FLOW_TMP_BY_ID)
    public ResponseEntity<ProcessFlowTmp> getProcessFlowTmpById(@RequestBody Request<String> data){
            if(!Request.isRequest(data))
                return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processFlowTmpService.getProcessFlowTmpById(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_DATA_ROOT_APPROVAL_SB)
    public ResponseEntity<ProcessFlowTmp> agreeProcessFlow(@RequestBody Request<AgreeProcessApprovalDto> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processFlowTmpService.agreeProcessApproval(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_DATA_ROOT_PROCESS_CANCEL)
    public ResponseEntity<ProcessFlowTmp> cancelProcessFlow(@RequestBody Request<AgreeProcessApprovalDto> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(processFlowTmpService.cancelProcessFlowChange(data.getData()));
    }

}
