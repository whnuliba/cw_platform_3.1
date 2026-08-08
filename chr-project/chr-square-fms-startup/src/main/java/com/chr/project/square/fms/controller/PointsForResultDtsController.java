package com.chr.project.square.fms.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.PointsForResultDts;
import com.chr.project.square.fms.service.PointsForResultDtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_POINTSFORRESULTDTS_ROOT)
public class PointsForResultDtsController {

    @Autowired
    private PointsForResultDtsService pointsForResultDtsService;

    @PostMapping(FmsUrlConstant.FMS_URL_POINTSFORRESULTDTS_ROOT_GETPOINTSFORRESULTDTS)
    public ResponseEntity<List<PointsForResultDts>> getPointsForResultDts(@RequestBody Request<Long> data){
        if(!Request.isRequest(data))
            return ResponseEntity.error(ErrorCode.PARAMETER_NULL);
        return ResponseEntity.success(pointsForResultDtsService.selectByHedId(data.getData()));
    }
}
