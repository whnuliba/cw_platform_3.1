package com.chr.fms.process.controller;

import com.chr.base.BaseController;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.entity.BusinessApprovalToDo;
import com.chr.fms.process.service.BusinessApprovalToDoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author wanghao
 * @date 2021/8/24 17:00
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsProcessUrlConstant.FMS_APPROVAL_TODO)
public class BusinessApprovalTodoController extends BaseController<BusinessApprovalToDoService, BusinessApprovalToDo> {
    @Autowired
    private BusinessApprovalToDoService businessApprovalService;
    @Override
    protected BusinessApprovalToDoService service() {
        return businessApprovalService;
    }
}
