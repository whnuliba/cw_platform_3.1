package com.cw.data.component.dto;

/**
 * @Author: wanghao
 * @Description: BizRelationDto
 * @Date: Create in 10:44 2024/1/5
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class BizRelationDto {
    private String bizType;
    private String bizCode;

    private String db;
    private String orgCode;
    private String menuGroup;

    public String getDb() {
        return db;
    }

    public void setDb(String db) {
        this.db = db;
    }

    public String getBizType() {
        return bizType;
    }

    public void setBizType(String bizType) {
        this.bizType = bizType;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getOrgCode() {
        return orgCode;
    }

    public void setOrgCode(String orgCode) {
        this.orgCode = orgCode;
    }

    public String getMenuGroup() {
        return menuGroup;
    }

    public void setMenuGroup(String menuGroup) {
        this.menuGroup = menuGroup;
    }
}
