package com.chr.project.wcs.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.CarryTaskPostDetail;
import com.chr.project.square.wcs.entity.UpdateUseState;
import com.chr.project.wcs.common.FmsUrlConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.chr.project.square.wcs.dto.CarryTaskInfoDto;
import com.chr.project.square.wcs.entity.CarryTaskInfo;
import com.chr.project.square.wcs.service.CarryTaskInfoService;

import java.util.List;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_CAYYRTASKINFO_ROOT)
public class CarryTaskInfoController
{
    @Autowired
    private CarryTaskInfoService carryTaskInfoService;

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CAYYRTASKINFO_ROOT_GETCAYYRTASKINFO)
    public ResponseEntity<CarryTaskInfo> getCarryTaskInfo(@RequestBody Page<CarryTaskInfoDto> data){
        return ResponseEntity.success(carryTaskInfoService.getCarryTaskInfo(data));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CAYYRTASKPOSTDETAIL_ROOT_GETCAYYRTASKPOSTDETAIL)
    public ResponseEntity<List<CarryTaskPostDetail>> getCarryTaskPostDetail(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(carryTaskInfoService.selectByTaskGroupId(data.getData()));
    }
    @PostMapping(FmsUrlConstant.WCS_URL_CANCEL_CARRY_TASK)
    public ResponseEntity<Object> getCancelCarryTask(@RequestBody UpdateUseState updateUseState){
       return carryTaskInfoService.getCancelCarryTask(updateUseState);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_RE_POST_TASK_DETAIL)
    public ResponseEntity<Object> getRePostTaskDetail(@RequestBody UpdateUseState updateUseState){
        return carryTaskInfoService.getRePostTaskDetail(updateUseState);
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_FINISH_TASK_DETAIL)
    public ResponseEntity<Object> getFinishTaskDetail(@RequestBody UpdateUseState updateUseState){
        return carryTaskInfoService.getFinishTaskDetail(updateUseState);
    }

}