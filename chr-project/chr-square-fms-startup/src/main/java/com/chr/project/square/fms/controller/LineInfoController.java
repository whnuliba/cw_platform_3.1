package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.LineInfo;
import com.chr.project.square.fms.service.LineInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @author wanghao
 * @date 2021/6/29 16:13
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_LINE_ROOT)
public class LineInfoController  extends BaseLongController<LineInfoService, LineInfo> {
    @Autowired
    private LineInfoService lineInfoService;
    @Override
    protected LineInfoService service() {
        return lineInfoService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_ALL)
    public ResponseEntity queryAll(){
      return ResponseEntity.success(lineInfoService.queryAll());
    }
}
