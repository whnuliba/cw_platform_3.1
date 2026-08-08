package com.chr.project.square.fms.dto;



import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
/**
 * ClassName CellUploadViewDto
 * Description
 * Create by 王浩
 * Date 2021/7/5 8:10
 */
@Data
public class CellUploadViewDto {
    private Integer status;

    private String lotNo;

    private Date startTime;

    private Date stopTime;

    private Integer lineState;

    private Integer cellState;

    private String orderNo;

    private String lineNo;

    private String lineName;

    private String cellType;

    private String cellTypeName;

    private String processCode;

    private String processId;

    private String processName;

    private String stopProcessCode;

    private String stopProcessName;

    private String cellBarCode;

    private String trayNo;

    private List<String> cellBarCodes;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间
}
