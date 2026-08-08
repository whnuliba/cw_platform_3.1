package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesNegativePressureOutboundBacklogPo
 * @Author: "XGP"
 * @Description: 负压化成出站待定
 * @Date: 2021/09/24 09:50
 * @Version: 1.0
 */
@Data
public class Fms2MesNegativePressureOutboundBacklogPo {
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
     * 工艺路线编码
     */
    private String workflowName;
    /**
     * 班次
     */
    private String workShift;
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
         * 环境温度
         */
        private String temperature;
        /**
         * 环境湿度
         */
        private String humidity;
        /**
         * 空气洁净度
         */
        private String airCleanliness;
        /**
         * 化成初始电压
         */
        private String initialVoltage;
        /**
         * 化成后电压
         */
        private String formationAfterVoltage;
        /**
         * 容量
         */
        private String capacity;
        /**
         * 判定结果
         */
        private String success;
        /**
         * 流程标志(复测/正常)
         */
        private String processMark;
        /**
         * 开始时间
         */
        private String startTime;
        /**
         * 结束时间
         */
        private String endTime;
        /**
         * 负压化成数据
         */
        private List<NegativePressureFormationContainer> NegativePressureFormationContainerListParam;

    }

    @Data
    public static class NegativePressureFormationContainer {
        /**
         * 设定工步
         */
        private String settingStepName;
        /**
         * 设定时间(min)
         */
        private String settingTime;
        /**
         * 设定电流（mA）
         */
        private String settingCurrent;
        /**
         * 设定电压(mV)
         */
        private String settingVoltage;
        /**
         * 设定截止电流(mA)
         */
        private String settingEndCurrent;
        /**
         * 设定循环次数
         */
        private String settingCycleFrequency;
        /**
         * 设定起始工步
         */
        private String settingStartStepName;
        /**
         * 设定截止工步
         */
        private String settingEndStepName;
        /**
         * 实际工步
         */
        private String actualStepName;
        /**
         * 实际时间(min)
         */
        private String actualTime;
        /**
         * 实际电流（mA）
         */
        private String actualCurrent;
        /**
         * 实际电压(mV)
         */
        private String actualVoltage;
        /**
         * 实际截止电流(mA)
         */
        private String actualEndCurrent;
        /**
         * 实际循环次数
         */
        private String actualCycleFrequency;
        /**
         * 实际起始工步
         */
        private String actualStartStepName;
        /**
         * 实际截止工步
         */
        private String actualEndStepName;
        /**
         * 工步开始容量
         */
        private String stepStartCapacity;
        /**
         * 工步结束容量
         */
        private String stepEndCapacity;
        /**
         * 工步开始电压
         */
        private String stepStartVoltage;
        /**
         * 工步结束电压
         */
        private String stepEndVoltage;
        /**
         * 工步开始电流
         */
        private String stepStartCurrent;
        /**
         * 工步结束电流
         */
        private String stepEndCurrent;
        /**
         * 工步开始能量
         */
        private String stepStartEnergy;
        /**
         * 工步结束能量
         */
        private String stepEndEnergy;

    }
}
