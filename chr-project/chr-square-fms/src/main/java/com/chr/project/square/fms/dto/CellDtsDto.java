package com.chr.project.square.fms.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/8/18 10:16
 * VERSION 1.0
 */
@Data
public class CellDtsDto {

    private String key;//OCV1,OCV2,IR1,K1,CAP,OCV3等
    private String trayCode;
    private int cellProcess;//OCV1,OCV2,IR1,K1,CAP,OCV3等

    @Data
    public static class CellValue{
        private int channel;
        private BigDecimal value;
        private String cellBarCode;
    }

    public static class CellDtsSubDto extends CellDtsDto{
        private List<CellValue> cellValues;
    }
}
