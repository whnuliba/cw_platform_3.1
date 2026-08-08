package com.chr.fms.process.controller;

import com.chr.base.BaseController;
import com.chr.common.result.ResponseEntity;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.FmsProcessUrlConstant;
import com.chr.fms.process.entity.ProcessInfo;
import com.chr.fms.process.service.ProcessInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author wanghao
 * @date 2021/6/22 10:55
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_DATA_ROOT)
public class ProcessController extends BaseController<ProcessInfoService, ProcessInfo> {
    @Autowired
    private ProcessInfoService processInfoService;

    @Override
    protected ProcessInfoService service() {
        return processInfoService;
    }
    @PostMapping(FmsProcessUrlConstant.FMS_URL_PROCESS_DATA_ROOT_ALL)
    public ResponseEntity<List<ProcessInfo>> queryAllProcess(){
        return ResponseEntity.success(processInfoService.queryAllProcess());
    }

    @PostMapping("guest/" + FmsProcessUrlConstant.FMS_URL_GET_GRADE_ROOT_ALL)
    public ResponseEntity<List<String>> geGrade(){
        return ResponseEntity.success(processInfoService.geGrade());
    }



}
