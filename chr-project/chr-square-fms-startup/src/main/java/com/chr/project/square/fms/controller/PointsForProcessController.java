package com.chr.project.square.fms.controller;

import com.chr.base.BaseController;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.dto.PointsForProcessDto;
import com.chr.project.square.fms.entity.PointsForProcess;
import com.chr.project.square.fms.service.PointsForProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_PointsForProcess_ROOT)
public class PointsForProcessController extends BaseController<PointsForProcessService, PointsForProcess>
{
    @Autowired
    private PointsForProcessService pointsForProcessService;
    @Override
    protected PointsForProcessService service() {
        return pointsForProcessService;
    }

    @PostMapping(FmsUrlConstant.FMS_URL_PointsForProcess_ROOT_PointsForProcess)
    public ResponseEntity<PointsForProcessDto> getPointsForProcess(@RequestBody Page<PointsForProcessDto> data){
        return ResponseEntity.success(pointsForProcessService.getPointsForProcess(data));
    }
}