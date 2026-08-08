package com.chr.project.square.fms.dto;

import lombok.Data;

/**
 * @author wanghao
 * @date 2021/10/18 19:34
 * VERSION 1.0
 */
@Data
public class CellStateResultDto {

    private String lineNo;
    private String processName;
    private int cellState;
    private String cellStateName;
    private int total;
    private String ngName;//不良项
}
