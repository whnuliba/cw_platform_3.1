package com.chr.sso.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author
 * 用户定义表
 */
@Data
public class UserInfo implements Serializable {
    private String userName;
    private String realName;
    private Integer useState;
    private Integer sex;
    private String email;
    private String deptId;
    private transient String loginUser;
    private String orgId;
    private String jobId;
    private String id;
    /**创建时间*/
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;
    private Integer status;
    private List<RoleInfo> roles;
    private List<String> factory;
    private String deptCode;
    private String deptName;
    private String orgCode;
    private String orgName;
    private Integer deptType;
    private String mobile;
    private List<String> userGroup;
    private String perm;
    private String leader;
    private String leaderName;
    private String leaderId;
    private String deptLeader;
    private String deptLeaderName;
    private String deptLeaderId;
    private static final long serialVersionUID = 1L;
}
