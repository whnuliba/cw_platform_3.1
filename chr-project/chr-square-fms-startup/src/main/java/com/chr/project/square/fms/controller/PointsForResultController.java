package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.base.BaseLongController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.PointsForResultDto;
import com.chr.project.square.fms.entity.PointsForResult;
import com.chr.project.square.fms.service.PointsForResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_POINTSFORRESULT_ROOT)
public class PointsForResultController extends BaseLongController<PointsForResultService, PointsForResult>
{
    @Autowired
    private PointsForResultService pointsForResultService;
    @Override
    protected PointsForResultService service() {
        return pointsForResultService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_POINTSFORRESULT_ROOT_GETPOINTSFORRESULT)
    public ResponseEntity<PointsForResult> getPointForResult(@RequestBody Page<PointsForResultDto> data){
        return ResponseEntity.success(pointsForResultService.getPointsForResult(data));
    }
}