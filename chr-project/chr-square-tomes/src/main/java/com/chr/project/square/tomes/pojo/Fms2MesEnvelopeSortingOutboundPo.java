package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesEnvelopeSortingOutboundPo
 * @Author: "XGP"
 * @Description: 包膜分选出站
 * @Date: 2021/09/24 13:53
 * @Version: 1.0
 */
@Data
public class Fms2MesEnvelopeSortingOutboundPo {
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
    private String shift;
    /**
     * 工艺路线编码
     */
    private String workFlow;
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
         * 底部蓝膜折边宽度
         */
        private String bottomWidth;
        /**
         * 侧边蓝膜重叠宽度
         */
        private String sideWidth;
        /**
         * 顶贴片粘贴偏移量
         */
        private String topOffLength;
        /**
         * 平整度
         */
        private String flatness;
        /**
         * 正极极高
         */
        private String anodeElectrodeHeight;
        /**
         * 负极极高
         */
        private String cathodeElectrodeHeight;
        /**
         * 正极肩高
         */
        private String anodeShoulderHeight;
        /**
         * 负极肩高
         */
        private String cathodeShoulderHeight;
        /**
         * 宽度
         */
        private String width;
        /**
         * 厚度
         */
        private String thickness;
        /**
         * 测试开始时间
         */
        private String startTime;
        /**
         * 尺寸位/压力
         */
        private String dimensionPressure;
        /**
         * 绝缘位/压力
         */
        private String insulationPressure;
        /**
         * 测试电压
         */
        private String testVoltage;
        /**
         * 漏电电流
         */
        private String leakageCurrent;
        /**
         * 测试耗时
         */
        private String timeDualTest;
        /**
         * 尺寸检测结果
         */
        private String testDimesionResult;
        /**
         * 绝缘检测结果
         */
        private String testInsulationResult;
        /**
         * 重量检测结果
         */
        private String testWeightResult;
        /**
         * 电芯重量
         */
        private String containerWeight;
    }
}
