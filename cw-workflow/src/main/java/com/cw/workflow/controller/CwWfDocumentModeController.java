package com.cw.workflow.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.sso.annotation.Anonymous;
import com.cw.workflow.model.CwWfDocumentMode;
import com.cw.workflow.service.CwWfDocumentModeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: wanghao
 * @Description: CwWfDocumentModeController
 * @Date: Create in 8:54 2023/10/31
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("wf-doc")
public class CwWfDocumentModeController extends WfBaseController<CwWfDocumentModeService,CwWfDocumentMode> {
    @Autowired
    private CwWfDocumentModeService cwWfDocumentModeService;
    @Override
    protected CwWfDocumentModeService service() {
        return cwWfDocumentModeService;
    }
    @Anonymous
    @PostMapping("doc-by-no")
    public ResponseEntity queryByDocNo(@RequestBody Request<String> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(cwWfDocumentModeService.selectByDocNo(data.getData()));
    }
    @Anonymous
    @PostMapping("doc-by-id")
    public ResponseEntity queryById(@RequestBody Request<String> data) {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(cwWfDocumentModeService.selectById(data.getData()));
    }

}
