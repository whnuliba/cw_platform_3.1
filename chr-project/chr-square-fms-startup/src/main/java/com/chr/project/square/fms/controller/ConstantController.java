package com.chr.project.square.fms.controller;

import com.chr.common.Constant;
import com.chr.common.MyObjectUtils;
import com.chr.common.ValueObject;
import com.chr.common.result.ResponseEntity;
import com.chr.project.square.fms.common.FmsUrlConstant;
import com.chr.project.square.fms.entity.CellStateCode;
import com.chr.project.square.fms.service.CellStateCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/6/25 13:13
 * VERSION 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.FMS_URL_CONSTANT_ROOT)
public class ConstantController {
    @Autowired
    private CellStateCodeService cellStateCodeService;
    @PostMapping(FmsUrlConstant.FMS_URL_CONSTANT_ROOT_TOOLS)
    public ResponseEntity<List<ValueObject>> getRackLoadStates(){
        return ResponseEntity.success(MyObjectUtils.getEnumList(Constant.ToolTypes.values()));
    }
    @PostMapping(FmsUrlConstant.FMS_URL_CONSTANT_ROOT_PROTOCOLS)
    public ResponseEntity<List<ValueObject>> getProtocolType() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(Constant.ProtocolType.values()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CONSTANT_ROOT_DEVICESTATES)
    public ResponseEntity<List<ValueObject>> getDeviceStateType() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(Constant.DeviceStateType.values()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CONSTANT_ROOT_APPROVAL_STATE)
    public ResponseEntity<List<ValueObject>> getApprovalState() {
        return ResponseEntity.success(MyObjectUtils.getEnumList(Constant.ApprovalStatus.values()));
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CONSTANT_ROOT_CELL_STATE)
    public ResponseEntity<List<ValueObject>> getCellState() {
        List<CellStateCode> cellStateCodes = cellStateCodeService.selectAll();
        List<ValueObject> list = new ArrayList<>();
        if(cellStateCodes!=null && cellStateCodes.size()>0)
            list = cellStateCodes.stream().map(c->{
                ValueObject valueObject = new ValueObject(c.getStateName(),c.getStateValue());
                return valueObject;
            }).collect(Collectors.toList());
        List<ValueObject> objectList =MyObjectUtils.getEnumList(Constant.CellStates.values());
        objectList.addAll(list);
        return ResponseEntity.success(objectList);
    }

}
