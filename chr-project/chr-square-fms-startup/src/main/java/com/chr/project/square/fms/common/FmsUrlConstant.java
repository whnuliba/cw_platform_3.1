package com.chr.project.square.fms.common;

import com.chr.project.square.fms.entity.CoatingProcess;

/**
 * @author wanghao
 * @date 2021/6/22 10:58
 * VERSION 1.0
 */
public interface FmsUrlConstant {
    public static final String FMS_URL_CONSTANT_ROOT ="constant";
    public static final String FMS_URL_CONSTANT_ROOT_TOOLS ="tool-type";
    public static final String FMS_URL_CONSTANT_ROOT_PROTOCOLS ="protocol-type";
    public static final String FMS_URL_CONSTANT_ROOT_DEVICESTATES="device-state-type";

    public static final String FMS_URL_CONSTANT_ROOT_APPROVAL_STATE="approve-state";

    public static final String FMS_URL_CONSTANT_ROOT_CELL_STATE="cell-state";
    //电池属性部分
    public static final String  FMS_URL_CELL_DATA_NO_AUTH= "guest/";
    public static final String  FMS_URL_CELL_DATA_ROOT= "cell-type";
    public static final String  FMS_URL_CELL_ROOT= "cell";
    public static final String  FMS_URL_CELL_MANUAL_ADD_ROOT= "manualSave";
    public static final String  FMS_URL_CELL_CHG_PROC_BY_TRAY= "update-process-by-tray";
    public static final String  FMS_URL_CELL_CHG_PROC_BY_CELL= "update-process-by-cell";
    public static final String  FMS_URL_CELL_CANCEL_BY_CELL= "cell_cancel_by_cell";
    public static final String  FMS_URL_CELL_SINGLE_SPLIT= "single-split";
    public static final String  FMS_URL_CELL_STOP_PROCESS_FILTER= "cell-filter";
    public static final String  FMS_URL_CELL_STOP_PROCESS_UNFILTER= "cell-unfilter";
    public static final String  FMS_URL_CELL_UPDATE_LINE_ORDER_TYPE= "cell-updateLineOrderType";

    public static final String  FMS_URL_CELL_SCAN_INFO_PROCESS= "scan_process_list";
    public static final String  FMS_URL_CELL_SCAN_INFO_PROP= "scan_cell_prop";


    public static final String  FMS_URL_CELL_ROOT_GET_CELLS= "getcells";
    public static final String  FMS_URL_CELL_ROOT_GET_CELLS_PROCESS_VALUE= "getcells_process_value";
    public static final String  FMS_URL_CELL_ROOT_GET_CELLS_PROCESS_FLOW= "getcells_process_flows";
    public static final String  FMS_URL_CELL_ROOT_GET_CELLS_PROCESS_FLOW_CODE= "getcells_process_flows_by_code";

    public static final String  FMS_URL_CELL_ROOT_GET_CELL_FLOWS= "get-cell-flows";
    public static final String  FMS_URL_CELL_ROOT_GET_CELL_BY_TRAY_NO= "get-cell-tray_no";
    public static final String  FMS_URL_CELL_DATA_ROOT_ALL= "getall";
    public static final String  FMS_URL_PROCESS_DATA_ROOT="process";
    public static final String  FMS_URL_PROCESS_DATA_ROOT_ALL="getall";
    public static final String  FMS_URL_PROCESS_FLOW_DATA_ROOT="process-flow";
    public static final String  FMS_URL_PROCESS_FLOW_HIS_DATA_ROOT="process-flow-his";
    public static final String  FMS_URL_PROCESS_FLOW_CELL_ID_DATA_ROOT="process-flow-cell_id";
    public static final String  FMS_URL_PROCESS_FLOW_DATA_ROOT_CHANGE_APPLY="process-flow-change-apply";
    public static final String  FMS_URL_PROCESS_DETAILS_TMP_DATA_ROOT="process-dts-tmp";

    public static final String  FMS_URL_PROCESS_DETAILS_DATA_ROOT="process-dts";

    public static final String  FMS_URL_PROCESS_DETAILS_HIS_DATA_ROOT="process-dts-his";


    public static final String  FMS_URL_PROCESS_FLOW_TMP_DATA_ROOT="process-flow-tmp";
    public static final String  FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT="process-flow-dts";
    public static final String  FMS_URL_PROCESS_FLOW_DTS_HIS_DATA_ROOT="process-flow-dts-his";
    public static final String  FMS_URL_PROCESS_TMP_FLOW_DTS_DATA_ROOT="process-flow-tmp-dts";
    public static final String   FMS_URL_PROCESS_FLOW_DATA_ROOT_SUBMIT_APPR ="process-flow-appr";
    public static final String   FMS_URL_PROCESS_FLOW_DATA_ROOT_GET_FLOW_TMP_BY_ID ="process-flow-by-id";

    public static final String   FMS_URL_PROCESS_FLOW_DATA_ROOT_APPROVAL_SB ="process-flow-approval-sb";

    public static final String   FMS_URL_PROCESS_FLOW_DATA_ROOT_PROCESS_CANCEL ="process-flow-tmp-cancel";

    public static final String   FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_PID="get-dts";
    public static final String   FMS_URL_PROCESS_FLOW_DTS_DATA_ROOT_QUERY_MXT="get-max-flowsort";
    public static final String   FMS_URL_PROCESS_FLOW_RELOAD_SRT="reload-sort";
    public static final String   FMS_URL_PROCESS_FLOW_SKIP="flow-skip-process";
    public static final String  FMS_URL_PROCESS_FLOW_DATA_ROOT_ADD="addflow";
    public static final String FMS_URL_ORDER_ROOT ="order";
    public static final String FMS_URL_ORDER_ROOT_GET_ORDERS ="get-orders";
    public static final String FMS_URL_ORDER_ROOT_FORCE_COMPLETE ="force-complete";
    public static final String FMS_URL_TRAY_TOOL_ROOT ="tool";
    public static final String FMS_URL_TRAY_TOOL_ROOT_TRAY_CODE ="tray_no_list";
    public static final String FMS_URL_ONELIQUIDPROCESS_ROOT="oneliquidprocess";
    public static final String FMS_URL_ONELIQUIDPROCESS_ROOT_GET_ONELIQUIDPROCESS="getoneliquidprocess";
    public static final String FMS_URL_TWOLIQUIDPROCESS_ROOT="twoliquidprocess";
    public static final String FMS_URL_TWOLIQUIDPROCESS_ROOT_GET_TWOLIQUIDPROCESS="gettwoliquidprocess";

    public static final String FMS_URL_HECHECKPROCESS_ROOT="hecheckprocess";
    public static final String FMS_URL_HECHECKPROCESS_ROOT_GET_HECHECKPROCESS="gethecheckprocess";

    public static final String FMS_URL_CoatingProcess_ROOT="coatingprocess";
    public static final String FMS_URL_CoatingProcess_ROOT_GetCoatingProcess="getcoatingprocess";


    public static final String FMS_URL_PointsForProcess_ROOT="pointsforprocess";
    public static final String FMS_URL_PointsForProcess_ROOT_PointsForProcess="getpointsforprocess";

    public static final String FMS_URL_ChargeProcess_ROOT="chargeprocess";
    public static final String FMS_URL_ChargeProcess_ROOT_GetChargeProcess="getchargeprocess";

    public static final String FMS_URL_LaserWeld_ROOT="laserweld";
    public static final String FMS_URL_LaserWeld_ROOT_GetLaserWeld="getlaserweld";

    public static final String FMS_URL_DeviceAlarm_ROOT="devicealarm";
    public static final String FMS_URL_DeviceAlarm_ROOT_GetDeviceAlarm="getdevicealarm";

    public static final String FMS_URL_DeviceStateCode_ROOT="devicestatecode";
    public static final String FMS_URL_DeviceStateCode_ROOT_GetDeviceStateCode="getdevicestatecode";

    public static final String FMS_URL_DeviceInfo_ROOT="deviceinfo";
    public static final String FMS_URL_DeviceInfo_ROOT_GetDeviceInfo="getdeviceinfo";
    public static final String FMS_URL_DeviceInfo_ROOT_GetAllDeviceInfo="getalldeviceinfo";

    public static final String FMS_URL_DeviceRealTimeState_ROOT="devicerealtimestate";
    public static final String FMS_URL_DeviceRealTimeState_ROOT_GetDeviceRealTimeState="getdevicerealtimestate";

    public static final String FMS_URL_DEVICEPERFORMANCE_ROOT="deviceperformance";
    public static final String FMS_URL_DEVICEPERFORMANCE_ROOT_GETPERFORMANCE="getdeviceperformance";

    public static final String FMS_URL_DCIR_ROOT="dcir";
    public static final String FMS_URL_DCIR_ROOT_GETDCIR="getdcir";

    public static final String FMS_URL_OCV1_ROOT="ocv1";
    public static final String FMS_URL_OCV1_ROOT_GETOCV1="getocv1";

    public static final String FMS_URL_OCV2_ROOT="ocv2";
    public static final String FMS_URL_OCV2_ROOT_GETOCV2="getocv2";

    public static final String FMS_URL_OCV3_ROOT="ocv3";
    public static final String FMS_URL_OCV3_ROOT_GETOCV3="getocv3";

    public static final String FMS_URL_CHARGERESULT_ROOT="chargeresult";
    public static final String FMS_URL_CHARGERESULT_ROOT_GETCHARGERESULT="getchargeresult";

    public static final String FMS_URL_CHARGERESULTDTS_ROOT="chargeresultdts";
    public static final String FMS_URL_CHARGERESULTDTS_ROOT_GETCHARGERESULTDTS="getchargeresultdts";

    public static final String FMS_URL_POINTSFORRESULT_ROOT="pointsforresult";
    public static final String FMS_URL_POINTSFORRESULT_ROOT_GETPOINTSFORRESULT="getpointsforresult";

    public static final String FMS_URL_POINTSFORRESULTDTS_ROOT="pointsforresultdts";
    public static final String FMS_URL_POINTSFORRESULTDTS_ROOT_GETPOINTSFORRESULTDTS="getpointsforresultdts";

    public static final String FMS_URL_SOCRESULT_ROOT="socresult";
    public static final String FMS_URL_SOCRESULT_ROOT_GETSOCRESULT="getsocresult";

    public static final String FMS_URL_SOCRESULTDTS_ROOT="socresultdts";
    public static final String FMS_URL_SOCRESULTDTS_ROOT_GETSOCRESULTDTS="getsocresultdts";


    public static final String FMS_URL_SUPELERESULT_ROOT="supeleresult";
    public static final String FMS_URL_SUPELERESULT_ROOT_GETSUPELERESULT="getsupeleresult";

    public static final String FMS_URL_SUPELERESULTDTS_ROOT="supeleresultdts";
    public static final String FMS_URL_SUPELERESULTDTS_ROOT_GETSUPELERESULTDTS="getsupeleresultdts";


    public static final String FMS_URL_LINE_ROOT ="line";
    public static final String FMS_URL_ALL ="all";
    public static final String FMS_URL_PLT_ROOT ="plt";
    public static final String FMS_URL_PLT_ROOT_GET_PLTS ="get-plts";
    public static final String FMS_URL_PLT_ROOT_GET_PLT_TRAY_NO ="get-plt_tray_no";
    public static final String FMS_URL_PLT_BREAK_UP ="break-up";
    public static final String FMS_URL_PLT_ROOT_HAND_BIND ="hand-bind-cell";
    public static final String FMS_BOM_ROOT ="bom";

    public static final String FMS_APPROVAL ="approval";

    public static final String FMS_APPROVAL_TODO ="approval-todo";

    public static final String FMS_APPROVAL_GETUSER ="approval-getuser";
    public static final String FMS_APPROVAL_ADDUSER ="adduser";
    public static final String FMS_APPROVAL_DELUSER ="deluser";
    public static final String FMS_CELL_STATE_CODE ="state-code";


    public static final String FMS_URL_HIS_CAP_REPORT ="his-cap-report";
    public static final String FMS_REPORT ="report";
    public static final String FMS_CELL_STATE_REPORT ="cell_state_count";
    public static final String FMS_DAILY_EFFICIENCY_STATISTICS_REPORT ="daily_efficiency_statistics";
    public static final String FMS_URL_FMS_TO_MES_INTER_ROOT ="fmstomesinter";


    public static final String FMS_SUBMIT_WORK_TO_SAP_ROOT ="fmssubmitworktosap";


    public static final String FMS_SPLIT_PLT_APPLY_ROOT ="split-plt-apply";


    public static final String FMS_OPERATION_LOG_ROOT ="operation-log";

    public static final String FMS_CELL_COMPLETE_PRODUCT_ORDER_ROOT ="cell-complete-product-order";


    public static final String FMS_EXTERNAL="external";

    public static final String FMS_EXTERNAL_INVOKE_CELL="invoke-cell";

    public static final String FMS_EXTERNAL_INVOKE_CELL_STATE="invoke-cell-state";

}
