package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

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