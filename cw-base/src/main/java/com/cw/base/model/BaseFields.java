package com.cw.base.model;

/**
 * @Author: wanghao
 * @Description: BaseFields
 * @Date: Create in 15:50 2024/1/11
 * @Modified by: USER
 * @ProjectName: chr-platform
 */

public class BaseFields {
    private String idField = "ID";
    private String createUserField ="CREATE_USER";
    private String createTimeField="CREATE_TIME";
    private String lastModifyUserField="LAST_MODIFY_USER";
    private String lastModifyTimeField="LAST_MODIFY_TIME";
    private String statusField="STATUS";

    public String getIdField() {
        return idField;
    }

    public void setIdField(String idField) {
        this.idField = idField;
    }

    public String getCreateUserField() {
        return createUserField;
    }

    public void setCreateUserField(String createUserField) {
        this.createUserField = createUserField;
    }

    public String getCreateTimeField() {
        return createTimeField;
    }

    public void setCreateTimeField(String createTimeField) {
        this.createTimeField = createTimeField;
    }

    public String getLastModifyUserField() {
        return lastModifyUserField;
    }

    public void setLastModifyUserField(String lastModifyUserField) {
        this.lastModifyUserField = lastModifyUserField;
    }

    public String getLastModifyTimeField() {
        return lastModifyTimeField;
    }

    public void setLastModifyTimeField(String lastModifyTimeField) {
        this.lastModifyTimeField = lastModifyTimeField;
    }

    public String getStatusField() {
        return statusField;
    }

    public void setStatusField(String statusField) {
        this.statusField = statusField;
    }

    /**
     *
     * @param idField ID
     * @param createUserField 创建用户
     * @param createTimeField 创建时间
     * @param lastModifyUserField 修改用户
     * @param lastModifyTimeField 修改时间
     * @param statusField 状态
     */
    public BaseFields(String idField, String createUserField, String createTimeField, String lastModifyUserField, String lastModifyTimeField, String statusField) {
        this.idField = idField;
        this.createUserField = createUserField;
        this.createTimeField = createTimeField;
        this.lastModifyUserField = lastModifyUserField;
        this.lastModifyTimeField = lastModifyTimeField;
        this.statusField = statusField;
    }

    public BaseFields() {
    }
}
