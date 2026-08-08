package com.chr.project.square.tomes.pojo;

import lombok.Data;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesUpperMaterialPo
 * @Author: "XGP"
 * @Description: 托盘进站通用接口
 * @Date: 2021/09/23 17:03
 * @Version: 1.0
 */
@Data
public class Fms2MesTrayIntoStationPo {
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
    private String workFlow;
    /**
     * 班次
     */
    private String shift;
    /**
     * 托盘号
     */
    private String trayName;
    /**
     * 电芯条码集合
     */
    private String containerNameList;


}
