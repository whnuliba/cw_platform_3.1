package com.chr.project.square.fms.dto.upload;

import com.chr.project.square.fms.entity.ChargeResultDts;
import com.chr.project.square.fms.entity.SupEleResultDts;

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
public class UploadSupEleResultDto {

    private String lotNo;
    private String cellType;
    private String workNo;
    private String workShift;
    private Integer deviceState;
    private Date inStation;
    private Date outStation;
    private String workPeople;
    private String deviceNo;
    private String processName;
    private String protectCode;
    private String lineNo;
    private String boxCode;
    private String flowCode;
    private String pltCode;
    private BigDecimal vacuum;
    private String remark;

    private List<SubSupEleResultDto> cells;
    @Data
    public static class SubSupEleResultDto{
        private String cellBarCode;
        private Integer cellState;
        private Integer channelNo;
        private Date beginTime;
        private Date endTime;
        /**是否复测*/
        private Integer retest;
        private BigDecimal totalCapacity;
        private BigDecimal beginVoltage;
        private BigDecimal endVoltage;
        private BigDecimal temperature;
        private String remark;
        private String errorCode;
        private List<SupEleResultDts> results;
    }

}
