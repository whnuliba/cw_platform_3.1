package com.chr.project.square.fms.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.SupEleResultDts;
import com.chr.project.square.fms.service.SupEleResultDtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_SUPELERESULTDTS_ROOT)
public class SupEleResultDtsController {

    @Autowired
    private SupEleResultDtsService supEleResultDtsService;

    @PostMapping(FmsUrlConstant.FMS_URL_SUPELERESULTDTS_ROOT_GETSUPELERESULTDTS)
    public ResponseEntity<List<SupEleResultDts>> getSupEleResultDts(@RequestBody Request<Long> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(supEleResultDtsService.selectByHedId(data.getData()));
    }
}