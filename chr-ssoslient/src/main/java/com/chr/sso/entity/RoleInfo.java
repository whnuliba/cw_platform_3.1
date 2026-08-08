package com.chr.sso.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author
 * 角色表
 */
@Data
public class RoleInfo implements Serializable {

    private String roleCode;

    private String roleName;

    private Integer roleMaxUser;
    private Integer roleType;
    private static final long serialVersionUID = 1L;
}
