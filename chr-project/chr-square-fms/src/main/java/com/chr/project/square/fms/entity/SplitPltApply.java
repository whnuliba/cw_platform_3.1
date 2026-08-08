package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class SplitPltApply extends BaseLongEntity implements Serializable {


    private String trayNo;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long actId;

    private String deviceNo;

    private String content;

    private static final long serialVersionUID = 1L;
}