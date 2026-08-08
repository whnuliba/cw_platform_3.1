package com.chr.project.square.fms.dto;

import lombok.Data;

/**
 * @author wanghao
 * @date 2021/11/27 22:10
 * @desc
 */
@Data
public class StopProcessDto {
    private String stopProcessId;
    private String cellBarCode;
    private String reason;
}
