package com.chr.project.square.tomes.common;

import com.chr.base.BaseUtil;
import com.chr.common.utils.DateTimeUtil;

import java.util.Date;

/**
 * ClassName MesConstant
 * Description
 * Create by 王浩
 * Date 2021/9/23 15:49
 */
public interface MesConstant {
    String KEY_PREFIX="FMS_TO_MES_";
    public enum FMS2MESKey{
        CHARGE_OUT("CHARGE_OUT","负压化成出站"),
        POINTS_OUT("POINTS_OUT","分容出站"),
        SOC_OUT("SOC_OUT","SOC出站"),
        ELE_OUT("ELE_OUT","补电出站"),
        DCIR_OUT("DCIR_OUT","DCIR出站"),
        OCV1_OUT("OCV1_OUT","OCV1出站"),
        OCV2_OUT("OCV2_OUT","OCV2出站"),
        OCV3_OUT("OCV3_OUT","OCV3出站"),
        COATINT_OUT("COATINT_OUT","包膜出站"),
        INV_IN_OUT("INV_IN_OUT","入库记录"),
        INV_OUT("INV_OUT","出库记录"),//added by muwm 2021-10-31 增加出库记录
        HECHECK_OUT("HECHECK_OUT","氦检出站"),
        LASERWELD_OUT("LASERWELD_OUT","激光焊接出站"),
        SECOND_LIQUID_OUT("SECOND_LIQUID_OUT","二注出站"),
        SPLIT_INFO("SPLIT_INFO","拆盘上报MES"),
        SUBMIT_CELL_TO_SAP("SUBMIT_CELL_TO_SAP","报工接口")
        ;
        FMS2MESKey(String value,String message){
            this.value=value;
            this.message=message;
        }
        private String value;
        private String message;

        public String getValue() {
            return value;
        }
        public void setValue(String value) {
            this.value = value;
        }
        public String getMessage() {
            return message;
        }
        public void setMessage(String message) {
            this.message = message;
        }
    }
     class MesValueUtils{
         public static String getKey(String prefix, MesConstant.FMS2MESKey fms2MESKey){
            String dateDay  = DateTimeUtil.getFormatDate(new Date(),"yyyyMMdd");
            StringBuilder keyStr = new StringBuilder();
            keyStr.append(prefix)
                    .append(fms2MESKey.getValue())
                    .append("_")
                    .append(dateDay)
                    .append("_")
                    .append(BaseUtil.getUUID().toUpperCase());
            return keyStr.toString();
        }
    }
}
