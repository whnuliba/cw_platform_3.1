package com.chr.project.square.tomes.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @ProjectName: chr-platform
 * @Package: com.chr.project.square.tomes.pojo
 * @ClassName: Fms2MesSecondaryInjectionLiquidOutboundPo
 * @Author: "XGP"
 * @Description: 二次注液出站
 * @Date: 2021/09/24 10:00
 * @Version: 1.0
 */
@Data
public class Fms2MesSecondLiquidOutPo {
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
         * 参数判断结果
         */
        private Integer success;
        /**
         * 不良代码
         */
        private String lossReason;
        /**
         * 位置信息
         */
        private String containerLocation;
        /**
         * 电解液氢氟酸含量
         */
        private BigDecimal electrolyteHfContent;
        /**
         * 电解液水含量
         */
        private BigDecimal electrolyteWaterContent;
        /**
         * 注液前真空度
         */
        private String fillingBeforeVacuum;
        /**
         * 回氦后真空度
         */
        private BigDecimal backHeAfterVacuum;
        /**
         * 二次注液时间
         */
        private BigDecimal secondFillingTime;
        /**
         * 电芯注液前重量
         */
        private BigDecimal fillingBeforeWeight;
        /**
         * 电芯注液后重量
         */
        private BigDecimal fillingAfterWeight;
        /**
         * 电解液保有量
         */
        private BigDecimal electrolyteHoldQty;
        /**
         * 材料B/N(电解液)条码
         */
        private String electrolyteContainer;
        /**
         * 单个电芯的生产时间
         */
        private Date startTime;
        /**
         * 单个电芯的结束时间
         */
        private Date endTime;
        /**
         * 环境温度
         */
        private BigDecimal temperature;
        /**
         * 环境湿度
         */
        private BigDecimal humidity;
        /**
         * 空气洁净度
         */
        private BigDecimal airCleanliness;
        /**
         * 静置站号
         */
        private String standLocation;
        /**
         * 注液站号
         */
        private String fillingLocation;
        /**
         * 杯号(注液嘴号)
         */
        private String capName;
        /**
         * 注液泵号
         */
        private String fillingPumpName;
        /**
         * 注液量(g)
         */
        private BigDecimal fillingQty;
        /**
         * 注液真空度
         */
        private BigDecimal fillingVacuum;
        /**
         * 注液嘴漏率
         */
        private BigDecimal fillingCupLeakRate;
        /**
         * 注液泵圈数
         */
        private BigDecimal fillingPumpCoils;
        /**
         * 注液泵速度
         */
        private BigDecimal fillingPumpSpeed;
        /**
         * 电解液存储时间(过期不能使用)
         */
        private BigDecimal electrolyteStoreTime;
        /**
         * 平压压力
         */
        private BigDecimal flatPressure;
        /**
         * 压力保护上限
         */
        private BigDecimal pressureUpProtect;
        /**
         * 抽真空度
         */
        private BigDecimal suckVacuum;
        /**
         * 注液回氦压力
         */
        private BigDecimal fillBackHePressure;
        /**
         * 材料B/N(密封钉)条码
         */
        private String nailContainer;

    }
}
