package com.chr.project.wcs.common;

import java.util.HashMap;
import java.util.Map;

public interface FmsUrlConstant {
    //PCS
    public static final String FMS_URL_CAYYRTASKINFO_ROOT="carrytaskinfo";
    public static final String FMS_URL_CAYYRTASKINFO_ROOT_GETCAYYRTASKINFO="getcarrytaskinfo";
    public static final String FMS_URL_CAYYRTASKPOSTDETAIL_ROOT_GETCAYYRTASKPOSTDETAIL="getcarrytaskpostdetail";

    public static final String FMS_URL_CAYYRTASKINFOHIS_ROOT="carrytaskinfohis";
    public static final String FMS_URL_CAYYRTASKINFOHIS_ROOT_GETCAYYRTASKINFOHIS="getcarrytaskinfohis";
    public static final String FMS_URL_CAYYRTASKPOSTDETAILHIS_ROOT_GETCAYYRTASKPOSTDETAILHIS="getcarrytaskpostdetailhis";

    String WCS_URL_FINISH_TASK_DETAIL = "FinishTaskDetail";
    String WCS_URL_RE_POST_TASK_DETAIL = "RePostTaskDetail";
    String WCS_URL_CANCEL_CARRY_TASK = "CancelCarryTask";


    public static final String  FMS_URL_CELL_DATA_NO_AUTH= "guest/";
    /**获取*/
    String WCS_URL_GET_CARRY_TYPE = "GetCarryType";
    String WCS_URL_GET_ALL_CONST = "GetAllConst";
    String WCS_URL_GET_ALL_CONST_REFRESH = "GetAllConstRefresh";

    String WCS_URL_GET_CONST_ROOT = "Const";

    String WCS_URL_GET_MATL_STATE = "GetMatlState";
    String WCS_URL_GET_CODE_STATE = "GetCodeState";
    String WCS_URL_GET_MES_STATE = "GetMesState";
    String WCS_URL_GET_LOC_TYPE = "GetLocType";
    String WCS_URL_GET_LOC_FUNC = "GetLocFunc";
    String WCS_URL_GET_ALLOCATE_TYPE = "GetAllocateType";
    String WCS_URL_GET_TASK_POST_STATE  = "GetTaskPostState";
    String WCS_URL_GET_TASK_TYPE  = "GetTaskType";
    String WCS_URL_GET_TASK_EXEC_STATE  = "GetTaskExecState";
    String WCS_URL_GET_ROBOT_CMD_TYPE  = "GetRobotCmdType";
    String WCS_URL_GET_DEVICE_STATE  = "GetDeviceState";
    String WCS_URL_GET_TASK_STATE  = "GetTaskState";
    String WCS_URL_GET_STOCKER_CMD_TYPE  = "GetStockerCmdType";
    String WCS_URL_GET_STOCKER_TASK_USE_FORK  = "GetStockerTaskUseFork";
    String WCS_URL_GET_FORK_STATE  = "GetForkState";
    String WCS_URL_GET_PLT_CARRY_STATE  = "GetPltCarryState";
    String WCS_URL_GET_PLT_LOAD_STATE  = "GetPltLoadState";
    String WCS_URL_GET_USE_STATE  = "GetUseState";
    String WCS_URL_GET_JOB_CTRLT_AG  = "GetJobCtrlTag";
    String WCS_URL_GET_RACK_MOVE_STATE  = "GetRackMoveState";
    String WCS_URL_GET_RACK_DEEP  = "GetRackDeep";
    String WCS_URL_GET_RACK_POS  = "GetRackPos";
    String WCS_URL_GET_RACK_LOADS_TATE  = "GetRackLoadState";
    String WCS_URL_GET_RACK_AUTO_STATE  = "GetRackAutoState";
    String WCS_URL_GET_RACK_WORK_STATE  = "GetRackWorkState";
    String WCS_URL_GET_DIR_STATE  = "GetDirState";
    String WCS_URL_GET_PLT_FUNC  = "GetPltFunc";
    String WCS_URL_GET_ROTATE_FLAG  = "GetRotateFlag";
    String WCS_URL_GET_CARRY_TASK_TYPE  = "GetCarryTaskType";
    String WCS_URL_GET_HAND_TASK_TYPE  = "GetHandTaskType";
    String WCS_URL_GET_RACK_CARLIBRAT_STATE  = "GetRackCarlibratState";
    String WCS_URL_GET_RACK_PRESS_STATE = "GetRackPressState";


    String WCS_URL_GET_JOB_DATA_ROOT = "JobData";
    String WCS_URL_GET_CARRY_JOB = "GetCarryJob";
    String WCS_URL_GET_CARRY_JOB_ITEM = "GetCarryJobItem";
    String WCS_URL_GET_FUNC_JOB = "GetFuncJob";
    String WCS_URL_UPDATE_CARRY_JOB_USE_STATE = "UpdateCarryJobUseState";
    String WCS_URL_UPDATE_CARRY_JOB_ITEM_USE_STATE = "UpdateCarryJobItemUseState";
    String WCS_URL_UPDATE_FUNC_JOB_USE_STATE= "UpdateFuncJobUseState";
    String WCS_URL_GET_CARRY_ROAD = "GetCarryRoad";
    String WCS_URL_UPDATE_ROAD_CACHE_COUNT = "UpdateRoadCacheCount";
    String WCS_URL_UPDATE_ROAD_USE_STATE = "UpdateRoadUseState";

    String WCS_URL_PALLET_ROOT = "Pallet";
    String WCS_URL_GET_PALLET_INFO = "GetPalletInfo";
    String WCS_URL_GET_MATL_INFO = "GetMatlInfo";
    String WCS_URL_UPDATE_LOC = "UpdateLoc";
    String WCS_URL_UPDATE_MATL_STATE = "UpdateMatlState";
    String WCS_URL_UPDATE_CODE_STATE = "UpdateCodeState";
    String WCS_URL_UPDATE_INTERFACE_STATE= "UpdateInterfaceState";

    String WCS_URL_CACHE_ROOT = "Cache";
    String WCS_URL_GET_MATL_CATE = "GetMatlCate";


    String WCS_URL_PLTPROC_TIME_VIEW_ROOT = "pltproctimeview";

}
