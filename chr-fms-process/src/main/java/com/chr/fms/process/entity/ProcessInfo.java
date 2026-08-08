package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * 
 */
@Data
public class ProcessInfo extends BaseEntity implements Serializable {

    private String processCode;

    private String processName;

    private Integer useState;

    private String template;

    private static final long serialVersionUID = 1L;
}