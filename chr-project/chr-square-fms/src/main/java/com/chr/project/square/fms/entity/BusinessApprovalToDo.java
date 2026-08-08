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