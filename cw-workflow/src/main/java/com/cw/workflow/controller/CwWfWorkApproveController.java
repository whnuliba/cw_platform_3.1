package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.chr.common.Assert;
import com.chr.common.CurrentUserHolder;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.sso.annotation.Anonymous;
import com.cw.workflow.WfConstants;
import com.cw.workflow.model.CwWfDocApprove;
import com.cw.workflow.model.CwWfWorkApprove;
import com.cw.workflow.service.CwWfWorkApproveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfWorkApproveController
 * @Date: Create in 9:34 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-work-approve")
public class CwWfWorkApproveController extends WfBaseController<CwWfWorkApproveService, CwWfWorkApprove> {

    @Autowired
    private CwWfWorkApproveService cwWfWorkApproveService;
    @Override
    protected CwWfWorkApproveService service() {
        return cwWfWorkApproveService;
    }

    @Override
    public ResponseEntity<Page> items(@RequestBody  Page<CwWfWorkApprove> data) {
        if(data.getRequestData()==null)
        {
            data.setRequestData(new CwWfWorkApprove());
        }
        data.getRequestData().setCurrUser(CurrentUserHolder.getCurrentUser().toString());
        return super.items(data);
    }

    @PostMapping("doApprove")
    @Anonymous
    public ResponseEntity doApprove(@RequestBody Request<CwWfWorkApprove> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        if(!StringUtil.isNoneEmpty(data.getData().getCurrUser())){
            Assert.notEmpty(CurrentUserHolder.getCurrentUser(),"当前用户未登录");
            data.getData().setCurrUser(CurrentUserHolder.getCurrentUser().toString());
        }
        Result result = cwWfWorkApproveService.doApprove(data.getData());
        return ResponseEntity.success(result.getData());
    }
    @PostMapping("approveDetails")
    @Anonymous
    public ResponseEntity approveDetails(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        return ResponseEntity.success(cwWfWorkApproveService.approveDetails(data.getData()).getData());
    }
    @PostMapping("queryById")
    @Anonymous
    public ResponseEntity queryById(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException("参数不能为空");
        return ResponseEntity.success(cwWfWorkApproveService.queryById(data.getData()));
    }
    @PostMapping("query-wait")
    @Anonymous
    public ResponseEntity  queryCountWaitByUser(){
        if(CurrentUserHolder.getCurrentUser()==null)
            throw new BussinessException("用户错误，不能为空");
        String user =CurrentUserHolder.getCurrentUser().toString();
       return  ResponseEntity.success(cwWfWorkApproveService.queryCountWaitByUser(user, WfConstants.wtStates.WAIT.getValue()));
    }
}
