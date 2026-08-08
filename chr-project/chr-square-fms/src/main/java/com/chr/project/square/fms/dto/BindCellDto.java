package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * ClassName BindCellDto
 * Description
 * Create by 王浩
 * Date 2021/6/30 19:03
 */
@Data
public class BindCellDto {
/**托盘ID*/
@JsonSerialize(using= ToStringSerializer.class)
private Long trayId;
/**电芯条码*/
private String cellBarCode;
//电池状态，OK还是NG
private Integer cellState;
/**电池通道*/
private Integer channel;
/**流程ID*/
private String processId;
}
