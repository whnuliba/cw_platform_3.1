package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class Fms2MesHeCheckPo {
    /**
     * 工厂编号
     */
    private String factoryName;
    /**
     * 产线编号
     */
    private String mfgLineName;
    /**
     * 设备编号
     */
    private String equipmentName;
    /**
     * 工序编号
     */
    private String specName;
    /**
     * 工单号
     */
    private String workOrder;
    /**
     * 班次
     */
    private String workShift;
    /**
     * 工艺路线编码
     */
    private String workflowName;
    /**
     * 托盘号
     */
    private String trayName;
    /**
     * 电芯条码集合
     */
    private List<Container> containerNameList;
    @Data
    public static class Container {
        /**
         * 电芯条码
         */
        private String containerName;
        /**
         * 不良代码
         */
        private String lossReason;
        /**
         * 位置信息
         */
        private String containerLocation;
        /**
         * 氦检漏率
         */
        private String heLeakDetectRate;
//        /**
////         * 氦检结果
////         */
////        private String heResult;
        /**
         * 腔体预抽真空报警设定(s)
         */
        private String chamberPrevacAlarmSetting;
        /**
         * 腔体预抽真空实际(Pa)
         */
        private String chamberPrevacTest;
        /**
         * 预抽真空时间设定(s)
         */
        private String chamberPrevacSettingTime;
        /**
         * 腔体真空报警设定(s)
         */
        private String chamberVacAlarmSetting;
        /**
         * 腔体真空实际(Pa)
         */
        private String chamberVacActualPressure;
        /**
         * 腔体抽真空时间设定(s)
         */
        private String chamberVacTimeSetting;
        /**
         * 检漏口压力设定(Pa)
         */
        private String leakagePressureSetting;
        /**
         * 检漏口压力实际(Pa)
         */
        private String leakageTestPressure;
        /**
         * 氦检时间设定(s)
         */
        private String heDetectTimeSetting;
        /**
         * 氦检报警值
         */
        private String heDetectAlarmSetting;
        /**
         * 氦检工位
         */
        private String heDetectStation;
        /**
         * 上传时间
         */
        private String startTime;

        private String endTime;

        private String success;

    }
}
