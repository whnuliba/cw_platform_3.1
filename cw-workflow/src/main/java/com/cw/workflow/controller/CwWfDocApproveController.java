package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.chr.common.*;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.sso.annotation.Anonymous;
import com.cw.workflow.WfConstants;
import com.cw.workflow.model.CwWfDocApprove;
import com.cw.workflow.service.CwWfDocApproveService;
import com.cw.workflow.utils.FactoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfDocApproveController
 * @Date: Create in 9:34 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-doc-approve")
public class CwWfDocApproveController extends WfBaseController<CwWfDocApproveService, CwWfDocApprove> {
    @Autowired
    private CwWfDocApproveService cwWfDocApproveService;
    @Override
    protected CwWfDocApproveService service() {
        return cwWfDocApproveService;
    }

    @Override
    public ResponseEntity<Page> items(@RequestBody  Page<CwWfDocApprove> data) {
        if(data.getRequestData()==null)
        {
            data.setRequestData(new CwWfDocApprove());
        }

        data.getRequestData().setCreateUser(CurrentUserHolder.getCurrentUser().toString());
        return super.items(data);
    }

    @Anonymous
    @PostMapping("doc-by-no")
    public ResponseEntity  queryByDocNo(@RequestBody Request<String> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(cwWfDocApproveService.selectByDocNo(data.getData()));
    }
    @Anonymous
    @PostMapping("createForm")
    public ResponseEntity   createForm(@RequestBody Request<CwWfDocApprove> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Object fcObj = CurrentFactoryHolder.getCurrentFactory();
        if(fcObj==null && StringUtil.isNoneEmpty(data.getData().getFactoryNo()))
            CurrentFactoryHolder.setFactory(data.getData().getFactoryNo());
        if(fcObj!=null && StringUtil.isNoneEmpty(data.getData().getFactoryNo()) && !fcObj.equals(data.getData().getFactoryNo()))
            CurrentFactoryHolder.setFactory(data.getData().getFactoryNo());
        data.getData().setApproveState(WfConstants.ApproveStates.CREATE.getValue());
        return ResponseEntity.success(cwWfDocApproveService.createForm(data.getData()).getData());
    }

    @Anonymous
    @PostMapping("submitFlow")
    public ResponseEntity   submitFlow(@RequestBody Request<CwWfDocApprove> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Object fcObj = CurrentFactoryHolder.getCurrentFactory();
        if(fcObj==null && StringUtil.isNoneEmpty(data.getData().getFactoryNo()))
            CurrentFactoryHolder.setFactory(data.getData().getFactoryNo());
        if(fcObj!=null && StringUtil.isNoneEmpty(data.getData().getFactoryNo()) && !fcObj.equals(data.getData().getFactoryNo()))
            CurrentFactoryHolder.setFactory(data.getData().getFactoryNo());
        return ResponseEntity.success(cwWfDocApproveService.submitFlow(data.getData()).getData());
    }

    @Anonymous
    @PostMapping("doc-by-id")
    public ResponseEntity queryById(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(cwWfDocApproveService.queryById(data.getData()));
    }
}
