package com.cw.data.component.dto;

/**
 * @Author: wanghao
 * @Description: TableNameDto
 * @Date: Create in 14:31 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class TableNameDto {
    private String dsName;
    private String dbName;
    private String tableName;
    private String comments;
    private String projectPath;

    public String getDsName() {
        return dsName;
    }

    public void setDsName(String dsName) {
        this.dsName = dsName;
    }

    public String getDbName() {
        return dbName;
    }

    public void setDbName(String dbName) {
        this.dbName = dbName;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getProjectPath() {
        return projectPath;
    }

    public void setProjectPath(String projectPath) {
        this.projectPath = projectPath;
    }
}
