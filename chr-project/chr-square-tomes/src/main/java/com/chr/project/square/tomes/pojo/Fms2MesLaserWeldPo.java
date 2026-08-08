package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

@Data
public class Fms2MesLaserWeldPo {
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
         * 参数判定结果
         */
        private String success;
        /**
         * 上钉偏移量
         */
        private String upNailOffset;

        /**
         * 焊接偏移量
         */
        private String weldingOffset;

        /**
         * 拉爆耐压强度
         */
        private String pressurizedTensileStrength;

        /**
         * 最大熔深
         */
        private String maxFusionDepth;
        /**
         * 最大熔宽
         */
        private String maxFusionWidth;

        /**
         * 有效熔深
         */
        private String effectiveFusionDepth;
        /**
         * 焊接工位
         */
        private String weldingStation;
        /**
         * 材料B/N(密封钉)条码
         */
        private String nailContainer;
        /**
         * 材料B/N(密封胶粒)条码
         */
        private String cpContainer;

        /**
         * 生产时间
         */
        private String startTime;
        /**
         * 环境湿度
         */
        private String humidity;

        /**
         * 环境温度
         */
        private String temperature;
        /**
         * 空气洁净度
         */
        private String airCleanliness;
        /**
         * 顶盖条码1
         */
        private String topCover;
        /**
         * 设备夹具1
         */
        private String jigName;
        /**
         * 清洗CCD检测结果1
         */
        private String cleanCcdResult;
        /**
         * 上钉CCD检测结果1
         */
        private String nailResult;
        /**
         * 焊接CCD检测结果1
         */
        private String weldCcdResult;
        /**
         * 结束时间1
         */
        private String endTime;
        /**
         * 焊后CCD检测结果1
         */
        private String weldingAfterCcdResult;
        /**
         * 激光清洗功率
         */
        private String laserCleanPower;
        /**
         * 激光清洗速度
         */
        private String laserCleanSpeed;
        /**
         * 激光清洗Z轴距离
         */
        private String laserCleanZPosition;
        /**
         * 激光清洗离焦量
         */
        private String laserCleanDePower;
        /**
         * 激光预焊保护气流量
         */
        private String laserPreweldGasFlow;
        /**
         * 保护气压
         */
        private String protectAirPressure;
        /**
         * 激光预焊功率
         */
        private String laserPreweldPower;
        /**
         * 激光预焊速度
         */
        private String laserPreweldSpeed;
        /**
         * 激光预焊频率
         */
        private String laserPreweldFrequency;
        /**
         * 激光预焊脉宽
         */
        private String laserPreweldPulseWidth;
        /**
         * 激光预焊离焦量
         */
        private String laserPreweldDePower;
        /**
         * 激光预焊保护气流量
         */
        private String laserPreweldProtectAirFlow;
        /**
         * 激光满焊功率
         */
        private String laserFullWelPower;

        /**
         * 激光满焊速度
         */
        private String laserFullWelSpeed;

        /**
         * 激光满焊脉宽
         */
        private String laserFullWelPulseWidth;

        /**
         * 保护气压
         */
        private String protectPressure;

        /**
         * 除尘风速
         */
        private String dustWindSpeed;
    }
}
