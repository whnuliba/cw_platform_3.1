package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.BusinessApproval;
import com.chr.project.square.fms.entity.BusinessApprovalUser;
import com.chr.project.square.fms.service.BusinessApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/24 17:00
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_APPROVAL)
public class BusinessApprovalController extends BaseController<BusinessApprovalService, BusinessApproval> {
    @Autowired
    private BusinessApprovalService businessApprovalService;
    @Override
    protected BusinessApprovalService service() {
        return businessApprovalService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_APPROVAL_GETUSER)
    public ResponseEntity<List<BusinessApprovalUser>> selectByBizId(@RequestBody  Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(businessApprovalService.selectByBizId(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_APPROVAL_ADDUSER)
    public ResponseEntity addApprovalUser(@RequestBody Request<BusinessApprovalUser> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
      return ResponseEntity.success(businessApprovalService.addApprovalUser(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_APPROVAL_DELUSER)
    public ResponseEntity delApprovalUser(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(businessApprovalService.delApprovalUser(data.getData()));
    }
}
