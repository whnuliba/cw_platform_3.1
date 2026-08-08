package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.SOCResultDto;
import com.chr.project.square.fms.entity.SOCResult;
import com.chr.project.square.fms.service.SOCResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_SOCRESULT_ROOT)
public class SOCResultController extends BaseLongController<SOCResultService, SOCResult>
{
    @Autowired
    private SOCResultService socResultService;
    @Override
    protected SOCResultService service() {
        return socResultService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_SOCRESULT_ROOT_GETSOCRESULT)
    public ResponseEntity<SOCResult> getSocResult(@RequestBody Page<SOCResultDto> data){
        return ResponseEntity.success(socResultService.getSOCResult(data));
    }
}