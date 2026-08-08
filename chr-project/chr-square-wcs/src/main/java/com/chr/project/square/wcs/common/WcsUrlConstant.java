package com.chr.project.square.wcs.common;

import com.chr.common.result.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

public interface WcsUrlConstant {
//     String PCS_URL_PATH_ROOT = "http://10.2.104.86:8902/FmsApi/";
     String PCS_URL_CONST_ROOT = "Const/";
     String GetCarryType = "GetCarryType";
     String GetMatlState = "GetMatlState";
     String GetCodeState = "GetCodeState";
     String GetMesState = "GetMesState";
     String GetLocType = "GetLocType";
     String GetLocFunc = "GetLocFunc";
     String GetAllocateType = "GetAllocateType";
     String GetTaskPostState  = "GetTaskPostState";
     String GetTaskType  = "GetTaskType";
     String GetTaskExecState  = "GetTaskExecState";
     String GetRobotCmdType  = "GetRobotCmdType";
     String GetDeviceState  = "GetDeviceState";
     String GetTaskState  = "GetTaskState";
     String GetStockerCmdType  = "GetStockerCmdType";
     String GetStockerTaskUseFork  = "GetStockerTaskUseFork";
     String GetForkState  = "GetForkState";
     String GetPltCarryState  = "GetPltCarryState";
     String GetPltLoadState  = "GetPltLoadState";
     String GetUseState  = "GetUseState";
     String GetJobCtrlTag  = "GetJobCtrlTag";
     String GetRackMoveState  = "GetRackMoveState";
     String GetRackDeep  = "GetRackDeep";
     String GetRackPos  = "GetRackPos";
     String GetRackLoadState  = "GetRackLoadState";
     String GetRackAutoState  = "GetRackAutoState";
     String GetRackWorkState  = "GetRackWorkState";
     String GetDirState  = "GetDirState";
     String GetPltFunc  = "GetPltFunc";
     String GetRotateFlag  = "GetRotateFlag";
     String GetCarryTaskType  = "GetCarryTaskType";
     String GetHandTaskType  = "GetHandTaskType";
     String GetRackCarlibratState  = "GetRackCarlibratState";
     String GetRackPressState = "GetRackPressState";


     String PCS_URL_JOB_DATA_ROOT = "JobData/";
     String GetCarryJob = "GetCarryJob";
     String GetCarryJobItem = "GetCarryJobItem";
     String GetFuncJob = "GetFuncJob";
     String UpdateCarryJobUseState = "UpdateCarryJobUseState";
     String UpdateCarryJobItemUseState = "UpdateCarryJobItemUseState";
     String UpdateFuncJobUseState = "UpdateFuncJobUseState";
     String GetCarryRoad = "GetCarryRoad";
     String UpdateRoadCacheCount = "UpdateRoadCacheCount";
     String UpdateRoadUseState = "UpdateRoadUseState";

     String PCS_URL_CARRY_TASK_ROOT = "CarryTask/";
     String FinishTaskDetail = "FinishTaskDetail";
     String RePostTaskDetail = "RePostTaskDetail";
     String CancelCarryTask = "CancelCarryTask";


     String WCS_URL_PALLET_ROOT = "Pallet/";
     String GetPalletInfo = "GetPalletInfo";
     String GetMatlInfo = "GetMatlInfo";
     String UpdateLoc = "UpdateLoc";
     String UpdateMatlState = "UpdateMatlState";
     String UpdateCodeState = "UpdateCodeState";
     String UpdateInterfaceState= "UpdateInterfaceState";


     String WCS_URL_CACHE_ROOT = "Cache/";
     String GetMatlCate = "GetMatlCate";


     Map<String,Object> pcsConstMap = new HashMap<>();
     String[] constPcsUrl = {"GetCarryType", "GetMatlState", "GetCodeState", "GetMesState", "GetLocType", "GetLocFunc", "GetAllocateType"
             , "GetTaskPostState", "GetTaskType", "GetTaskExecState", "GetRobotCmdType", "GetDeviceState", "GetTaskState"
             , "GetStockerCmdType", "GetStockerTaskUseFork", "GetForkState", "GetPltCarryState", "GetPltLoadState", "GetUseState"
             , "GetJobCtrlTag", "GetRackMoveState", "GetRackDeep", "GetRackPos", "GetRackLoadState", "GetRackAutoState", "GetRackWorkState"
             , "GetDirState", "GetPltFunc", "GetRotateFlag", "GetCarryTaskType", "GetHandTaskType", "GetRackCarlibratState", "GetRackPressState"
     };
}
    
     
     
     

