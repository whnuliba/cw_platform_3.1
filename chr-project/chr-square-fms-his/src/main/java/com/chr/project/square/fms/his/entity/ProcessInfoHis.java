package com.chr.project.square.fms.his.entity;

import com.chr.base.BaseEntity;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * 
 */
@Data
public class ProcessInfoHis extends HisBaseEntity implements Serializable {

    private String processCode;

    private String processName;

    private Integer useState;

    private String template;

    private static final long serialVersionUID = 1L;
}