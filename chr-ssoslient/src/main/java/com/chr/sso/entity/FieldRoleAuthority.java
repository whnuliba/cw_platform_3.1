package com.chr.sso.entity;

import lombok.Data;

import java.util.List;

/**
 * @Author: wanghao
 * @Description: RoleAuthorityDto
 * @Date: Create in 15:04 2024/5/7
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class FieldRoleAuthority {
    private boolean isAuth;
    private List<ColumnRoleList> fields;

    public boolean isAuth() {
        return isAuth;
    }

    public void setAuth(boolean auth) {
        isAuth = auth;
    }

    public List<ColumnRoleList> getFields() {
        return fields;
    }

    public void setFields(List<ColumnRoleList> fields) {
        this.fields = fields;
    }

    public FieldRoleAuthority(Boolean isAuth) {
        this.isAuth = isAuth;
    }

    public FieldRoleAuthority(){}
}
