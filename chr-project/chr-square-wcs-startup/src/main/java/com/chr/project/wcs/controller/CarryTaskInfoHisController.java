package com.chr.project.wcs.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.dto.CarryTaskinfoHisDto;
import com.chr.project.square.wcs.entity.CarryTaskInfoHis;
import com.chr.project.square.wcs.entity.CarryTaskPostDetail;
import com.chr.project.square.wcs.entity.CarryTaskPostDetailHis;
import com.chr.project.square.wcs.service.CarryTaskHisInfoService;
import com.chr.project.wcs.common.FmsUrlConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_CAYYRTASKINFOHIS_ROOT)
public class CarryTaskInfoHisController
{
    @Autowired
    private CarryTaskHisInfoService carryTaskInfoService;

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CAYYRTASKINFOHIS_ROOT_GETCAYYRTASKINFOHIS)
    public ResponseEntity<CarryTaskInfoHis> getCarryTaskInfo(@RequestBody Page<CarryTaskinfoHisDto> data){
        return ResponseEntity.success(carryTaskInfoService.getCarryTaskHisInfo(data));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.FMS_URL_CAYYRTASKPOSTDETAILHIS_ROOT_GETCAYYRTASKPOSTDETAILHIS)
    public ResponseEntity<List<CarryTaskPostDetailHis>> getCarryTaskPostDetail(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(carryTaskInfoService.selectByTaskGroupId(data.getData()));
    }
}