package com.cw.data.component.dto;

import java.util.List;

/**
 * @Author: wanghao
 * @Description: FieldRole
 * @Date: Create in 8:05 2023/12/28
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class FieldRoleDto {
    private String roleCode;
    private String tableName;
    private String tableId;
    private List<ColumnField> fields;

    public List<ColumnField> getFields() {
        return fields;
    }

    public void setFields(List<ColumnField> fields) {
        this.fields = fields;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableId() {
        return tableId;
    }

    public void setTableId(String tableId) {
        this.tableId = tableId;
    }

    public static class ColumnField{
      private String columnName;
      private String columnId;
      private String tableRoleId;

        public String getColumnName() {
            return columnName;
        }

        public void setColumnName(String columnName) {
            this.columnName = columnName;
        }

        public String getColumnId() {
            return columnId;
        }

        public void setColumnId(String columnId) {
            this.columnId = columnId;
        }

        public String getTableRoleId() {
            return tableRoleId;
        }

        public void setTableRoleId(String tableRoleId) {
            this.tableRoleId = tableRoleId;
        }
    }
}
