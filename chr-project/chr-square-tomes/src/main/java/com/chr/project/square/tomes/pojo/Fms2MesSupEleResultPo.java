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
 * @ClassName: Fms2MesPowerConfirmedPo
 * @Author: "XGP"
 * @Description: 补电出站待定
 * @Date: 2021/09/24 13:50
 * @Version: 1.0
 */
@Data
public class Fms2MesSupEleResultPo {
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
        private String ambientTemperature;
        /**
         * 环境湿度
         */
        private String ambientHumidity;
        /**
         * 空气洁净度
         */
        private String airCleanliness;
        /**
         * 初始电压
         */
        private BigDecimal initialVoltage;
        /**
         * 电压筛选
         */
        private String voltageScreening;
        /**
         * 温度
         */
        private BigDecimal temperature;
        /**
         * 判定结果
         */
        private Integer judgmentResult;
        /**
         * 流程标志(复测/正常)
         */
        private Integer processSign;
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
        private List<CellDts> powerSupplementList;
    }

    @Data
    public static class CellDts {
        /**
         * 设定工步
         */
        private Integer setWorkStep;
        /**
         * 设定时间(min)
         */
        private String setTime;
        /**
         * 设定电流（mA）
         */
        private BigDecimal setCurrent;
        /**
         * 设定电压(mV)
         */
        private BigDecimal setVoltage;
        /**
         * 设定截至电流(mA)
         */
        private BigDecimal setCutOffCurrent;
        /**
         * 设定循环次数
         */
        private String setNumOfCycles;
        /**
         * 设定起始工步
         */
        private String setStartStep;
        /**
         * 设定截至工步
         */
        private String setUpToWorkStep;
        /**
         * 实际工步
         */
        private String actualWorkStep;
        /**
         * 实际时间(min)
         */
        private String actualTime;
        /**
         * 实际电流（mA）
         */
        private BigDecimal actualCurrent;
        /**
         * 实际电压(mV)
         */
        private BigDecimal actualVoltage;
        /**
         * 实际截至电流(mA)
         */
        private BigDecimal actualCutOffCurrent;
        /**
         * 实际循环次数
         */
        private Integer actualNumOfCycles;
        /**
         * 实际起始工步
         */
        private String actualStartStep;
        /**
         * 实际截至工步
         */
        private String actualCutOffWorkStep;
        /**
         * 工步开始容量
         */
        private BigDecimal stepStartCapacity;
        /**
         * 工步结束容量
         */
        private BigDecimal stepEndCapacity;
        /**
         * 工步开始电压
         */
        private BigDecimal stepStartVoltage;
        /**
         * 工步结束电压
         */
        private BigDecimal stepEndVoltage;
        /**
         * 工步开始电流
         */
        private BigDecimal stepStartCurrent;
        /**
         * 工步结束电流
         */
        private BigDecimal stepEndCurrent;
        /**
         * 工步开始能量
         */
        private BigDecimal workStepStartEnergy;
        /**
         * 工步结束能量
         */
        private BigDecimal workStepEndEnergy;
    }
}
