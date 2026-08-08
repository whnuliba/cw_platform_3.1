package com.chr.project.square.wcs.service;

import com.chr.common.result.ResponseEntity;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.wcs.service
 * @ClassName: ConstService
 * @Author: "XGP"
 * @Description:
 * @Date: 2021/09/06 09:44
 * @Version: 1.0
 */
public interface ConstService {

    /**
     * 获取
     *
     * @Author XGP
     * @Date 2021/09/06 09:45
     * @param 
     * @return com.chr.common.result.ResponseEntity<java.lang.Object>
     **/
    ResponseEntity<Object> GetCarryType();
    ResponseEntity<Object> GetMatlState();
    ResponseEntity<Object> GetCodeState();
    ResponseEntity<Object> GetMesState();
    ResponseEntity<Object> GetLocType();
    ResponseEntity<Object> GetLocFunc();
    ResponseEntity<Object> GetAllocateType();
    ResponseEntity<Object> GetTaskPostState();
    ResponseEntity<Object> GetTaskType();
    ResponseEntity<Object> GetTaskExecState();
    ResponseEntity<Object> GetRobotCmdType();
    ResponseEntity<Object> GetDeviceState();
    ResponseEntity<Object> GetTaskState();
    ResponseEntity<Object> GetStockerCmdType();
    ResponseEntity<Object> GetStockerTaskUseFork();
    ResponseEntity<Object> GetForkState();
    ResponseEntity<Object> GetPltCarryState();
    ResponseEntity<Object> GetPltLoadState();
    ResponseEntity<Object> GetUseState();
    ResponseEntity<Object> GetJobCtrlTag();
    ResponseEntity<Object> GetRackMoveState();
    ResponseEntity<Object> GetRackDeep();
    ResponseEntity<Object> GetRackPos();
    ResponseEntity<Object> GetRackLoadState();
    ResponseEntity<Object> GetRackAutoState();
    ResponseEntity<Object> GetRackWorkState();
    ResponseEntity<Object> GetDirState();
    ResponseEntity<Object> GetPltFunc();
    ResponseEntity<Object> GetRotateFlag();
    ResponseEntity<Object> GetCarryTaskType();
    ResponseEntity<Object> GetHandTaskType();
    ResponseEntity<Object> GetRackCarlibratState();
    ResponseEntity<Object> GetRackPressState();
    ResponseEntity<Object> AllConstRefresh();

}
