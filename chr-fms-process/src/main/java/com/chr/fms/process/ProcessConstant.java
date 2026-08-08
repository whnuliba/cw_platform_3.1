package com.chr.fms.process;

/**
 * @Author: wanghao
 * @Description: ProcessConstant
 * @Date: Create in 14:12 2023/11/16
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface ProcessConstant {
    public static final String FLOW_VERSION_NO="FLOW_VERSION_NO";
    public static final String APPROVAL_NO="BS";


    String FMS_EXCE_PROCESS_FLOW_NOT_PROCESS = "当前工艺无流程,请点击流程后添加具体流程！";


    /**
     * 计算等级相关异常
     * */
    String FMS_EXCEPTION_GRADE_NO_GROUP_DISK_INFORMATION = "当前托盘无组盘信息,托盘号[{0}]";
    String FMS_EXCEPTION_TARN_NO_NO_CELL_INFO = "当前托盘内无电芯信息,托盘号[{0}]";
    String FMS_EXCEPTION_CELL_TYPE_MULTIPLE = "当前托盘电芯存在多个电芯类型,电芯类型为[{0}]";
    String FMS_EXCEPTION_NO_CELL_TYPE = "当前电芯类型不存在！电芯类型[{0}]";
    String FMS_EXCEPTION_CELL_PROCESS_MULTIPLE = "当前托盘电芯存在多个工艺流程,工艺流程为[{0}]";
    String FMS_EXCEPTION_REQUEST_PROCESS_NOT_EXIST = "当前请求工艺不存在,工艺为[{0}]";
    String FMS_EXCEPTION_REQUEST_PROCESS_NOT_CONSISTENT = "当前请求工艺与电芯工艺不一致,请求工艺为[{0}],电芯工艺为[{1}]";
    String FMS_EXCEPTION_CURRENT_CELLTYPE_PROCESS_NO_EXIST = "当前电芯类型不存在[{0}]工艺流程，请前往工艺流程查看！";
    String FMS_EXCEPTION_CURRENT_PROCESS_DTS_NO_EXIST = "当前电芯工艺[{}]不存在详细参数！";
}
