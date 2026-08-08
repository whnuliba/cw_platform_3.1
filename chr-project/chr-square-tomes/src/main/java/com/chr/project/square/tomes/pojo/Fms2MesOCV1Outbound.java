package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesOCV1Outbound
 * @Author: "XGP"
 * @Description: OCV1出站
 * @Date: 2021/09/24 13:46
 * @Version: 1.0
 */
@Data
public class Fms2MesOCV1Outbound {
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
     * 托盘进站时间
     */
    private String trayStartTime;
    /**
     * 托盘出站时间
     */
    private String trayEndTime;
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
         * OCV1
         */
        private String ocv1;
        /**
         * IMP1
         */
        private String imp1;

        private String startTime;

        private String endTime;

        private String success;
    }
}
