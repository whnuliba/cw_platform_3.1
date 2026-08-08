package com.chr.project.wcs.controller;

import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import com.chr.project.square.wcs.common.WcsUrlConstant;
import com.chr.project.square.wcs.service.ConstService;
import com.chr.project.square.wcs.service.impl.ConstServiceImpl;
import com.chr.project.wcs.common.FmsUrlConstant;
import org.omg.CORBA.PRIVATE_MEMBER;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.wcs.controller
 * @ClassName: ConstController
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/06 09:31
 * @Version: 1.0
 */
@RestController
@RequestMapping(FmsUrlConstant.WCS_URL_GET_CONST_ROOT)
public class ConstController {

    @Autowired
    private ConstService constService;

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_ALL_CONST)
    public ResponseEntity<Object> GetAllConst(){
        return ResponseEntity.success(WcsUrlConstant.pcsConstMap);
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_ALL_CONST_REFRESH)
    public ResponseEntity<Object> AllConstRefresh(){
        return constService.AllConstRefresh();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_CARRY_TYPE)
    public ResponseEntity<Object> GetCarryType(){
        return constService.GetCarryType();
    }


    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_MATL_STATE)
    public ResponseEntity<Object> GetMatlState() {
        return constService.GetMatlState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_CODE_STATE)
    public ResponseEntity<Object> GetCodeState() {
        return constService.GetCodeState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_MES_STATE)
    public ResponseEntity<Object> GetMesState() {
        return constService.GetMesState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_LOC_TYPE)
    public ResponseEntity<Object> GetLocType() {
        return constService.GetLocType();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_LOC_FUNC)
    public ResponseEntity<Object> GetLocFunc() {
        return constService.GetLocFunc();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_ALLOCATE_TYPE)
    public ResponseEntity<Object> GetAllocateType() {
        return constService.GetAllocateType();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_TASK_POST_STATE)
    public ResponseEntity<Object> GetTaskPostState() {
        return constService.GetTaskPostState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_TASK_TYPE)
    public ResponseEntity<Object> GetTaskType() {
        return constService.GetTaskType();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_TASK_EXEC_STATE)
    public ResponseEntity<Object> GetTaskExecState() {
        return constService.GetTaskExecState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_ROBOT_CMD_TYPE)
    public ResponseEntity<Object> GetRobotCmdType() {
        return constService.GetRobotCmdType();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_DEVICE_STATE)
    public ResponseEntity<Object> GetDeviceState() {
        return constService.GetDeviceState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_TASK_STATE)
    public ResponseEntity<Object> GetTaskState() {
        return constService.GetTaskState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_STOCKER_CMD_TYPE)
    public ResponseEntity<Object> GetStockerCmdType() {
        return constService.GetStockerCmdType();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_STOCKER_TASK_USE_FORK)
    public ResponseEntity<Object> GetStockerTaskUseFork() {
        return constService.GetStockerTaskUseFork();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_FORK_STATE)
    public ResponseEntity<Object> GetForkState() {
        return constService.GetForkState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_PLT_CARRY_STATE)
    public ResponseEntity<Object> GetPltCarryState() {
        return constService.GetPltCarryState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_PLT_LOAD_STATE)
    public ResponseEntity<Object> GetPltLoadState() {
        return constService.GetPltLoadState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_USE_STATE)
    public ResponseEntity<Object> GetUseState() {
        return constService.GetUseState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_JOB_CTRLT_AG)
    public ResponseEntity<Object> GetJobCtrlTag() {
        return constService.GetJobCtrlTag();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_MOVE_STATE)
    public ResponseEntity<Object> GetRackMoveState() {
        return constService.GetRackMoveState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_DEEP)
    public ResponseEntity<Object> GetRackDeep() {
        return constService.GetRackDeep();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_POS)
    public ResponseEntity<Object> GetRackPos() {
        return constService.GetRackPos();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_LOADS_TATE)
    public ResponseEntity<Object> GetRackLoadState() {
        return constService.GetRackLoadState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_AUTO_STATE)
    public ResponseEntity<Object> GetRackAutoState() {
        return constService.GetRackAutoState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_WORK_STATE)
    public ResponseEntity<Object> GetRackWorkState() {
        return constService.GetRackWorkState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_DIR_STATE)
    public ResponseEntity<Object> GetDirState() {
        return constService.GetDirState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_PLT_FUNC)
    public ResponseEntity<Object> GetPltFunc() {
        return constService.GetPltFunc();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_ROTATE_FLAG)
    public ResponseEntity<Object> GetRotateFlag() {
        return constService.GetRotateFlag();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_CARRY_TASK_TYPE)
    public ResponseEntity<Object> GetCarryTaskType() {
        return constService.GetCarryTaskType();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_HAND_TASK_TYPE)
    public ResponseEntity<Object> GetHandTaskType() {
        return constService.GetHandTaskType();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_CARLIBRAT_STATE)
    public ResponseEntity<Object> GetRackCarlibratState() {
        return constService.GetRackCarlibratState();
    }

    @PostMapping(FmsUrlConstant.FMS_URL_CELL_DATA_NO_AUTH+FmsUrlConstant.WCS_URL_GET_RACK_PRESS_STATE)
    public ResponseEntity<Object> GetRackPressState() {
        return constService.GetRackPressState();
    }

}
