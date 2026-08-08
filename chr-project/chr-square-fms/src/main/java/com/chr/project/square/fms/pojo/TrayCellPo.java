package com.chr.project.square.fms.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @Class TrayCellPo
 * @author: wanghao
 * @Date:2022/3/14 10:57
 * @Version 1.0
 */
@Data
public class TrayCellPo {
    private String processCode;
    private String lotNo;
    private String cellType;
    private String lineNo;
    private String deviceNo;
    private String lotAttr1;
    private String lotAttr2;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;
    private String trayNo;
    private List<Cell> cells;
    @Data
    public static class Cell{
        private int channel;
        private String cellBarCode;
        private Integer cellState;
        private String lotAttr1;
        private String lotAttr2;
        private String lotAttr3;
        private String lotAttr4;
    }
}
