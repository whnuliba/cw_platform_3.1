package com.chr.project.square.fms.dto;

import com.chr.project.square.fms.entity.TrayOrToolInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;

/**
 * ClassName PltInfoDto
 * Description
 * Create by 王浩
 * Date 2021/9/13 11:11
 */
@Data
public class PltInfoDto extends TrayOrToolInfo implements Serializable {
    @JsonSerialize(using= ToStringSerializer.class)
    private Long actId;
}
