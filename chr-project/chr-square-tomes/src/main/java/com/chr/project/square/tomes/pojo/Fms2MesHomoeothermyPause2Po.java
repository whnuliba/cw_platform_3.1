package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesHomoeothermyPause2Po
 * @Author: "XGP"
 * @Description: 常温静置2出站
 * @Date: 2021/09/24 13:47
 * @Version: 1.0
 */
@Data
public class Fms2MesHomoeothermyPause2Po {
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
         * 电芯入库时间
         */
        private String startTime;
        /**
         * 电芯出库时间
         */
        private String endTime;
        /**
         * 货架位置信息
         */
        private String storageLocation;
        /**
         * 静置时间
         */
        private String standTime;
        /**
         * 温度
         */
        private String temp;
    }
}
