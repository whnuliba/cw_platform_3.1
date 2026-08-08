package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.SupEleResultDto;
import com.chr.project.square.fms.entity.SupEleResult;
import com.chr.project.square.fms.service.SupEleResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_SUPELERESULT_ROOT)
public class SupEleResultController extends BaseLongController<SupEleResultService, SupEleResult>
{
    @Autowired
    private SupEleResultService supEleResultService;
    @Override
    protected SupEleResultService service() {
        return supEleResultService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_SUPELERESULT_ROOT_GETSUPELERESULT)
    public ResponseEntity<SupEleResult> getSupEleResult(@RequestBody Page<SupEleResultDto> data){
        return ResponseEntity.success(supEleResultService.getSupEleResult(data));
    }
}