package com.chr.sso.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author
 *
 */
@Data
public class Department extends BaseEntity implements Serializable {

    private String deptName;

    private String deptCode;

    private String pid;

    private Integer sort;

    private Integer deptType;

    private Integer deptGrade;

    private String orgId;

    private String jobDsc;

    private String leader;
    private String leaderName;
    private String leaderId;

    private static final long serialVersionUID = 1L;
}
