package com.chr.project.square.fms.dto.upload;

import com.chr.project.square.fms.entity.SOCResultDts;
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
public class UploadSOCResultDto {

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
    private List<SubSOCResultDto> cells;
    @Data
    public static class SubSOCResultDto{
        private String cellBarCode;
        private Integer cellState;
        private Integer channelNo;
        private Date beginTime;
        private Date endTime;
        private BigDecimal totalCapacity;
        private BigDecimal beginVoltage;
        private BigDecimal endVoltage;
        private BigDecimal temperature;
        private String remark;
        /**是否复测*/
        private Integer retest;
        private String errorCode;
        private List<SOCResultDts> results;
    }

}
