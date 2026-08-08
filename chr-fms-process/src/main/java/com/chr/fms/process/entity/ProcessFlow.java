package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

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

    private String cellId;

    private String flowVersion;

    private Integer changeType;
    /**
     * 流程类型
     */
    private Integer flowType;

    private String graph;

    private String productType;

    private static final long serialVersionUID = 1L;
}