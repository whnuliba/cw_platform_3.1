package com.chr.project.wcs.controller;

import com.chr.common.Request;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.wcs.entity.CarryJob;
import com.chr.project.square.wcs.entity.CarryRoad;
import com.chr.project.square.wcs.entity.FuncJob;
import com.chr.project.square.wcs.entity.UpdateUseState;
import com.chr.project.square.wcs.service.ConstService;
import com.chr.project.square.wcs.service.JobDataService;
import com.chr.project.wcs.common.FmsUrlConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.wcs.controller
 * @ClassName: JobDataController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/06 10:40
 * @Version: 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.WCS_URL_GET_JOB_DATA_ROOT)
public class JobDataController {

    @Autowired
    private JobDataService jobDataService;

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_CARRY_JOB)
    public ResponseEntity<Object> getCarryJob(@RequestBody Page<CarryJob> page){
        return jobDataService.getCarryJob(page);
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_CARRY_JOB_ITEM)
    public ResponseEntity<Object> getCarryJobItem(@RequestBody Request<String> data){
        return jobDataService.getCarryJobItem(data.getData());
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_FUNC_JOB)
    public ResponseEntity<Object> getFuncJob(@RequestBody Page<FuncJob> page){
        return jobDataService.getFuncJob(page);
    }

    @PostMapping(FmsUrlConstant.WCS_URL_UPDATE_CARRY_JOB_USE_STATE)
    public ResponseEntity<Object> updateCarryJobUseState(@RequestBody UpdateUseState updateUseState){
        return jobDataService.updateCarryJobUseState(updateUseState);
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_UPDATE_CARRY_JOB_ITEM_USE_STATE)
    public ResponseEntity<Object> updateCarryJobItemUseState(@RequestBody UpdateUseState updateUseState){
        return jobDataService.updateCarryJobItemUseState(updateUseState);
    }

    @PostMapping(FmsUrlConstant.WCS_URL_UPDATE_FUNC_JOB_USE_STATE)
    public ResponseEntity<Object> updateFuncJobUseState(@RequestBody UpdateUseState updateUseState){
        return jobDataService.updateFuncJobUseState(updateUseState);
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_CARRY_ROAD)
    public ResponseEntity<Object> getCarryRoad(@RequestBody Page<CarryRoad> page){
        return jobDataService.getCarryRoad(page);
    }

    @PostMapping(FmsUrlConstant.WCS_URL_UPDATE_ROAD_CACHE_COUNT)
    public ResponseEntity<Object> updateRoadCacheCount(@RequestBody UpdateUseState updateUseState){
        return jobDataService.updateRoadCacheCount(updateUseState);
    }

    @PostMapping(FmsUrlConstant.WCS_URL_UPDATE_ROAD_USE_STATE)
    public ResponseEntity<Object> updateRoadUseState(@RequestBody UpdateUseState updateUseState){
        return jobDataService.updateRoadUseState(updateUseState);
    }
}
