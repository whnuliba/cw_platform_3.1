package com.chr.project.square.fms.dto.upload;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class UploadOCV3ResultDto {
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
    private List<UploadOCV3ResultDto.SubUploadOCV3ResultDto> cells;
    @Data
    public static class SubUploadOCV3ResultDto
    {
        private String cellBarCode;
        private Integer channelNo;
        private Integer cellState;
        private BigDecimal OCV;
        private BigDecimal IMP;
        private BigDecimal PPSV;//正极极柱与壳体电压
        private BigDecimal NPCV;//负极极柱与盖板电压
        private String remark;
        private String errorCode;
        /**是否复测*/
        private Integer retest;

    }
}