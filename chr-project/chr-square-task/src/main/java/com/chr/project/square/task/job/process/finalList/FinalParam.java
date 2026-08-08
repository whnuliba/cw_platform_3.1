package com.chr.project.square.task.job.process.finalList;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class FinalParam {
    public static final String SYS_PARAMS_CLEAR_DATA_FMS_REQUEST_LOG_CLEAR = "SYS_PARAMS_CLEAR_DATA_FMS_REQUEST_LOG_CLEAR";
    public static final String SYS_PARAMS_CLEAR_DATA_FMS_TO_MES_CLEAR = "SYS_PARAMS_CLEAR_DATA_FMS_TO_MES_CLEAR";
    public static final String SYS_PARAMS_CLEAR_DATA_FMS_TO_SAP_CLEAR = "SYS_PARAMS_CLEAR_DATA_FMS_TO_SAP_CLEAR";
    public static final String SYS_PARAMS_CLEAR_DATA_CELL_COMPLETE_PRODUCT_ORDER_CLEAR = "SYS_PARAMS_CLEAR_DATA_CELL_COMPLETE_PRODUCT_ORDER";
    public static final String SYS_PARAMS_CLEAR_DATA_DEVICEREAL_DAILYEFFICIENCY_DEVICESTOP_CLEAN = "SYS_PARAMS_CLEAR_DATA_DEVICEREAL_DAILYEFFICIENCY_DEVICESTOP_CLEAN";

    public static String getDate(int amount){
        Date date =new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, amount);
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return format.format(calendar.getTime());
    }
}