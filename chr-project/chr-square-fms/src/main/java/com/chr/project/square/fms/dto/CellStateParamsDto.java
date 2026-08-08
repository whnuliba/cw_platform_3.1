package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * @author wanghao
 * @date 2021/10/18 19:33
 * VERSION 1.0
 */
@Data
public class CellStateParamsDto {
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;
    private String lineNo;
}
