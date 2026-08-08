package com.chr.project.square.fms.dto.upload;

import com.chr.project.square.fms.entity.ChargeResultDts;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/12 9:51
 * VERSION 1.0
 */
@Data
public class UploadChargeResultDto {
    /**批次号*/
    private String lotNo;
    /**电池类型*/
    private String cellType;
    /**生产工单*/
    private String workNo;
    /**班次*/
    private String workShift;
    /**设备状态*/
    private Integer deviceState;
    /**进站*/
    private Date inStation;
    /**出站*/
    private Date outStation;
    /**操作人*/
    private String workPeople;
    /**设备编码*/
    private String deviceNo;
    /**工序名称*/
    private String processName;
    /**保护编码*/
    private String protectCode;
    /**线体*/
    private String lineNo;
    /**箱体*/
    private String boxCode;
    /**流程编码*/
    private String flowCode;
    /**托盘条码*/
    private String pltCode;
    /**真空度*/
    private BigDecimal vacuum;
    /**备注*/
    private String remark;
    private List<SubChargeResultDto> cells;
    @Data
    public static class SubChargeResultDto{
        private String cellBarCode;
        private Integer cellState;
        private Integer channelNo;
        private Date beginTime;
        private Date endTime;
        private BigDecimal totalCapacity;
        private BigDecimal beginVoltage;
        private BigDecimal endVoltage;
        private BigDecimal temperature;
        /**是否复测*/
        private Integer retest;
        private List<ChargeResultDts> results;
        private String remark;
        private String errorCode;
    }

}
