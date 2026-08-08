package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesSemifinishedArticlesWarehousing
 * @Author: "XGP"
 * @Description: 半成品入库
 * @Date: 2021/09/24 14:48
 * @Version: 1.0
 */
public class Fms2MesSemifinishedArticlesWarehousing {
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
         * 库位信息
         */
        private String storageLocation;
        /**
         * 位置信息
         */
        private String containerLocation;
    }
}
