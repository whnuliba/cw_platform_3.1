package com.chr.fms.process.dto;
import lombok.Data;

/**
 * ClassName ResquestPeocessDto
 * Description
 * Create by 王浩
 * Date 2021/9/1 8:23
 */
@Data
public class RequestProcessDto {
    private String processCode;//工序
    private String trayNo; //托盘号
    private String flowCode;//A21 或者A22
    private String cellBarCode;
    private String cellType;//电芯类型
    private Integer state;//状态，是否复测、还是正常等
    private String udf1;
    private String udf2;
    private String udf3;
}
