package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesSemifinishedArticlesOutboundAndOCV3Outbound
 * @Author: "XGP"
 * @Description: 半成品出库+OCV3出站
 * @Date: 2021/09/24 13:52
 * @Version: 1.0
 */
@Data
public class Fms2MesSemifinishedArticlesOutboundAndOCV3Outbound {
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
         * OCV3
         */
        private String ocv3;
        /**
         * IMP3
         */
        private String imp3;
        /**
         * 正极极柱与壳体电压
         */
        private String anodeVoltage;
        /**
         * 负极极柱与盖板电压
         */
        private String cathodeVoltage;
    }
}
