package com.chr.fms.process;

/**
 * @Author: wanghao
 * @Description: FmsProcessUrlConstant
 * @Date: Create in 14:41 2023/11/16
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class FmsProcessUrlConstant {
    //电池属性部分
    public static final String  FMS_URL_CELL_DATA_NO_AUTH= "guest/";

    public static final String  FMS_URL_CELL_DATA_ROOT_ALL= "getall";
    public static final String  FMS_URL_PROCESS_DATA_ROOT="process";
    public static final String  FMS_URL_PROCESS_DATA_ROOT_ALL="getall";
    public static final String  FMS_URL_GET_GRADE_ROOT_ALL="geGrade";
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


    public static final String   FMS_URL_PROCESS_FLOW_CREATE_OR_UPDATE="createOrUpdate";

    public static final String  FMS_URL_PROCESS_FLOW_DATA_ROOT_ADD="addflow";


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

    public static final String FMS_URL_CELLCLEAN_ROOT="cellclean";
    public static final String FMS_URL_CELLCLEAN_ROOT_GET_CELLCLEAN="getcellclean";

    public static final String FMS_URL_CELL_UPDATE_CELL_STATE="cell-updateCellState";
    public static final String FMS_URL_CELL_UPDATE_CELL_STATE_BATCH="cell-updateCellStateBatch";


    public static final String FMS_URL_OUTBOUNDPLAN_ROOT="outboundPlan";
    public static final String FMS_URL_OUTBOUNDPLAN_ROOT_MANUAL_ACTIVATION="manual_activation_outboundPlan";
    public static final String FMS_URL_OUTBOUNDPLAN_ROOT_CANCEL="cancel";
    public static final String FMS_URL_OUTBOUNDPLAN_ROOT_FINISH="finish";
}
