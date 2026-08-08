package com.chr.project.square.fms.dto;
import lombok.Data;
/**
 * ClassName SplitPltStateDto
 * Description
 * Create by 王浩
 * Date 2021/9/6 8:49
 */
@Data
public class SplitPltStateDto {
    private String trayNo;
    private String cellBarCode;
    private Integer state;
    private String msg;
}
