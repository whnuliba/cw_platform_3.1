package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class ProcessFlow  extends BaseEntity implements Serializable {

    private String flowCode;

    private String flowName;

    private Integer useState;

    private String cellType;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long cellId;

    private String flowVersion;

    private Integer changeType;
    /**
     * 流程类型
     */
    private Integer flowType;
    private static final long serialVersionUID = 1L;
}