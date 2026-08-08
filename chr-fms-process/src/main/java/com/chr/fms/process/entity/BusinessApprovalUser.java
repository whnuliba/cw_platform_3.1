package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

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