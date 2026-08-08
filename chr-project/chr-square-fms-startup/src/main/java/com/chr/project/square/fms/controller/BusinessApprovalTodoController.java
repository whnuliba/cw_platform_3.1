package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.BusinessApproval;
import com.chr.project.square.fms.entity.BusinessApprovalToDo;
import com.chr.project.square.fms.entity.BusinessApprovalUser;
import com.chr.project.square.fms.service.BusinessApprovalService;
import com.chr.project.square.fms.service.BusinessApprovalToDoService;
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
@RequestMapping(FmsUrlConstant.FMS_APPROVAL_TODO)
public class BusinessApprovalTodoController extends BaseController<BusinessApprovalToDoService, BusinessApprovalToDo> {
    @Autowired
    private BusinessApprovalToDoService businessApprovalService;
    @Override
    protected BusinessApprovalToDoService service() {
        return businessApprovalService;
    }
}
