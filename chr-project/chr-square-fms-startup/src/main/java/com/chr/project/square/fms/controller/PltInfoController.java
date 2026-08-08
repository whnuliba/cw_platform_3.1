package com.chr.project.square.fms.controller;

import com.chr.base.BaseLongController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.HandleBindCellDto;
import com.chr.project.square.fms.dto.PltInfoDto;
import com.chr.project.square.fms.entity.PltInfo;
import com.chr.project.square.fms.entity.PltInfoView;
import com.chr.project.square.fms.service.PltInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ClassName PltInfoController
 * Description
 * Create by 王浩
 * Date 2021/7/1 13:27
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_PLT_ROOT)
public class PltInfoController extends BaseLongController<PltInfoService, PltInfo> {
    @Autowired
    private PltInfoService pltInfoService;
    @PostMapping(FmsUrlConstant.FMS_URL_PLT_ROOT_GET_PLTS)
    public ResponseEntity<Page> getCells(@RequestBody Page<PltInfoView> data){
        return ResponseEntity.success(pltInfoService.getPlts(data));
    }
    @Override
    protected PltInfoService service() {
        return pltInfoService;
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_PLT_ROOT_GET_PLT_TRAY_NO)
    public ResponseEntity<PltInfoDto> selectPltInfoByToolNo(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
         return   ResponseEntity.success(pltInfoService.selectPltInfoByToolNo(data.getData()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PLT_ROOT_HAND_BIND)
    public ResponseEntity createPltInfo(@RequestBody Request<HandleBindCellDto> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        Result result = pltInfoService.handleBindCell(data.getData());
        if(!result.isSuccess())
            return ResponseEntity.error(result.getMessage());
        return ResponseEntity.success(result.getData());
    }
    @PostMapping(FmsUrlConstant.FMS_URL_PLT_BREAK_UP)
    public ResponseEntity breakUp(@RequestBody Request<Long> data){
        return ResponseEntity.success(pltInfoService.breakUp(data.getData()));
    }

}
