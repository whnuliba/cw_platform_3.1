package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * 
 */
@Data
public class ProcessDetails extends BaseEntity implements Serializable {

    private String processId;

    private String deviceNo;

    private Integer useState;

    private String flowDtId;

    private String processContent;
    private String version;
    private static final long serialVersionUID = 1L;
}