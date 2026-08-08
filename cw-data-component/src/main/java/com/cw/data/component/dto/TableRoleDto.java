package com.cw.data.component.dto;

/**
 * @Author: wanghao
 * @Description: TableRoleDto
 * @Date: Create in 9:33 2023/12/28
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class TableRoleDto {
    private String bizCode;
    private String roleCode;
    private String tableId;

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public String getBizCode() {
        return bizCode;
    }

    public void setBizCode(String bizCode) {
        this.bizCode = bizCode;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }
}
