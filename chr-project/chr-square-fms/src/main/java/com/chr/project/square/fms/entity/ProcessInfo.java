package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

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