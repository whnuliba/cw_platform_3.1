package com.chr.project.square.fms.dto.upload;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
@Data
public class UploadDCIRResultDto {
    private Date inStation;
    private Date outStation;
    private String lotNo;
    private String cellType;
    private String workNo;
    private String workShift;
    private String workPeople;
    private Integer deviceState;
    private String deviceNo;
    private String processName;
    private String lineNo;
    private String pltCode;
    private List<UploadDCIRResultDto.SubUploadDCIRResultDto> cells;
    @Data
    public class SubUploadDCIRResultDto
    {
        private String cellBarCode;
        private Integer channelNo;
        private Integer cellState;
        private BigDecimal OCV;//起始电压
        private BigDecimal testTime;//测试时间
        private BigDecimal DCIR;//DCIR值
        private BigDecimal testI;//测试电流
        private String remark;
        private String errorCode;
        /**是否复测*/
        private Integer retest;
    }
}
