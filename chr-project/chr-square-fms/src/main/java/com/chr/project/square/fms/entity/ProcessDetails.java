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
public class ProcessDetails extends BaseEntity implements Serializable {

    private String processId;

    private String deviceNo;

    private Integer useState;

    private String flowDtId;

    private String processContent;
    private String version;
    private static final long serialVersionUID = 1L;
}