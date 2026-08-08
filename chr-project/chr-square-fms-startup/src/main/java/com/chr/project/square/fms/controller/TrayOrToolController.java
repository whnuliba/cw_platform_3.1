package com.chr.project.square.fms.controller;


import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.TrayCellDto;
import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.chr.project.square.fms.service.CellUploadService;
import com.chr.project.square.fms.service.TrayOrToolInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author mwm
 * @date 2021/6/23 13:15
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_TRAY_TOOL_ROOT)
public class TrayOrToolController extends BaseLongController<TrayOrToolInfoService, TrayOrToolInfo>
{
    @Autowired
    private TrayOrToolInfoService trayOrToolInfoService;
    @Autowired
    private CellUploadService cellUploadService;
    @Override
    protected TrayOrToolInfoService service() {
        return trayOrToolInfoService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_TRAY_TOOL_ROOT_TRAY_CODE)
    public ResponseEntity<List<TrayCellDto>> selectByTrayNo(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(cellUploadService.selectTrayCellByTrayNo(data.getData()));
    }
}
