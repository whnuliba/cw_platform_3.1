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
public class BusinessApprovalUser  extends BaseEntity implements Serializable{
    private String bizId;

    private String userId;

    private static final long serialVersionUID = 1L;
}