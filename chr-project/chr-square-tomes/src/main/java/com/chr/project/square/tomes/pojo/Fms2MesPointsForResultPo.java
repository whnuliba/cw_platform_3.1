package com.chr.project.square.tomes.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesPointsForTheOutboundPo
 * @Author: "XGP"
 * @Description: 分容出站
 * @Date: 2021/09/24 13:43
 * @Version: 1.0
 */
@Data
public class Fms2MesPointsForResultPo {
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
    private List<Cells> containerNameList;

    @Data
    public static class Cells {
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
        private BigDecimal temperature;
        /**
         * 环境湿度
         */
        private String humidity;
        /**
         * 空气洁净度
         */
        private String airCleanliness;
        /**
         * 初始电压
         */
        private String startVoltage;
        /**
         * 电压筛选
         */
        private String voltageSelect;
        /**
         * 容量
         */
        private BigDecimal capacity;
        /**
         * DC容量
         */
        private String dcCapacity;
        /**
         * 判定结果
         */
        private Integer success;
        /**
         * 流程标志(复测/正常)
         */
        private Integer processMark;
        /**
         * 开始时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        @JSONField(format= "yyyy-MM-dd HH:mm:ss")
        private Date startTime;
        /**
         * 结束时间
         */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        @JSONField(format= "yyyy-MM-dd HH:mm:ss")
        private Date endTime;
        /**
         * 负压化成数据
         */
        private List<CellDts> formationDataList;
    }

    @Data
    public static class CellDts {
        /**
         *设定工步
         */
        private Integer settingStepName;
        /**
         *设定时间(min)
         */
        private String settingTime;
        /**
         *设定电流（mA）
         */
        private String settingCurrent;
        /**
         *设定电压(mV)
         */
        private String settingVoltage;
        /**
         *设定截止电流(mA)
         */
        private String settingEndCurrent;
        /**
         *设定循环次数
         */
        private String settingCycleFrequency;
        /**
         *设定起始工步
         */
        private String settingStartStepName;
        /**
         *设定截止工步
         */
        private String settingEndStepName;
        /**
         *实际工步
         */
        private String actualStepName;
        /**
         *实际时间(min)
         */
        private String actualTime;
        /**
         *实际电流（mA）
         */
        private BigDecimal actualCurrent;
        /**
         *实际电压(mV)
         */
        private BigDecimal actualVoltage;
        /**
         *实际截止电流(mA)
         */
        private BigDecimal actualEndCurrent;
        /**
         *实际循环次数
         */
        private Integer actualCycleFrequency;
        /**
         *实际起始工步
         */
        private String actualStartStepName;
        /**
         *实际截止工步
         */
        private String actualEndStepName;
        /**
         *工步开始容量
         */
        private BigDecimal stepStartCapacity;
        /**
         *工步结束容量
         */
        private BigDecimal stepEndCapacity;
        /**
         *工步开始电压
         */
        private BigDecimal stepStartVoltage;
        /**
         *工步结束电压
         */
        private BigDecimal stepEndVoltage;
        /**
         *工步开始电流
         */
        private BigDecimal stepStartCurrent;
        /**
         *工步结束电流
         */
        private BigDecimal stepEndCurrent;
        /**
         *工步开始能量
         */
        private BigDecimal stepStartEnergy;
        /**
         *工步结束能量
         */
        private BigDecimal stepEndEnergy;
        /**
         * 电芯条码
         * */
        private String containerName;
    }
}
