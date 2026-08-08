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
public class BusinessApproval  extends BaseEntity implements Serializable {
    private String bizCode;

    private String bizName;

    private String uri;

    private static final long serialVersionUID = 1L;
}