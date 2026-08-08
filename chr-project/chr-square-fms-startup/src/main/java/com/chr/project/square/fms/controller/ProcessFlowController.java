package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.Constant;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.ProcessChangeApplyDto;
import com.chr.project.square.fms.entity.ProcessFlow;
import com.chr.project.square.fms.entity.ProcessFlowTmp;
import com.chr.project.square.fms.entity.ProcessFlowView;
import com.chr.project.square.fms.entity.ProcessInfo;
import com.chr.project.square.fms.service.ProcessFlowService;
import com.chr.project.square.fms.service.ProcessFlowTmpService;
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
@RequestMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_DATA_ROOT)
public class ProcessFlowController extends BaseController<ProcessFlowService, ProcessFlow> {
    @Autowired
    private ProcessFlowService processFlowService;

    @Override
    protected ProcessFlowService service() {
        return processFlowService;
    }
    @RequestMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_DATA_ROOT_CHANGE_APPLY)
    public ResponseEntity processChangeApply(@RequestBody Request<ProcessChangeApplyDto> data){
        Result<Integer> result = null;
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        if( Constant.ProcessChangeTypes.FLOW.getValue()==data.getData().getChangeType() ||Constant.ProcessChangeTypes.DELETE.getValue()==data.getData().getChangeType() )
            result = processFlowService.flowChangeApply(data.getData().getBizId(),data.getData().getChangeType());
        if( Constant.ProcessChangeTypes.PARAM.getValue() ==data.getData().getChangeType())
            result = processFlowService.paramChangeApply(data.getData().getBizId(),data.getData().getChangeType());
        if(!result.isSuccess())
            return ResponseEntity.error();
        return ResponseEntity.success();
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PROCESS_FLOW_CELL_ID_DATA_ROOT)
    public ResponseEntity processFlowByCellId(@RequestBody ProcessFlow processFlow){
       return  ResponseEntity.success(processFlowService.selectByCellTypeId(processFlow.getCellId()));
    }

}
