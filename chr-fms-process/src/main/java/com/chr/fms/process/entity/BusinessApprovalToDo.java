package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * 
 */
@Data
public class BusinessApprovalToDo extends BaseEntity implements Serializable {

    private String bizId;

    private String uri;

    private String preUser;

    private String nextUser;

    private String userId;

    private String postUser;

    private String bizName;

    private String bizCode;

    private String sourceId;

    private static final long serialVersionUID = 1L;
}