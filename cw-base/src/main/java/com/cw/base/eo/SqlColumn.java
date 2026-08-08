package com.cw.base.eo;

/**
 * @Author: wanghao
 * @Description: SqlColumn
 * @Date: Create in 16:11 2023/12/27
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlColumn {
    private String columnName;
    private MySqlType columnType;
    private Integer length;

    private Object defaultValue;

    private String comment;

    public Object getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(Object defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getColumnName() {

        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public MySqlType getColumnType() {
        return columnType;
    }

    public void setColumnType(MySqlType columnType) {
        this.columnType = columnType;
    }

    public Integer getLength() {
        return length;
    }

    public void setLength(Integer length) {
        this.length = length;
    }

    public SqlColumn(String columnName, MySqlType columnType, Integer length) {
        this.columnName = columnName;
        this.columnType = columnType;
        this.length = length;
    }

    public SqlColumn(String columnName, MySqlType columnType, Integer length, Object defaultValue, String comment) {
        this.columnName = columnName;
        this.columnType = columnType;
        this.length = length;
        this.defaultValue = defaultValue;
        this.comment = comment;
    }

    public SqlColumn(String columnName, MySqlType columnType) {
        this.columnName = columnName;
        this.columnType = columnType;
    }

    public SqlColumn() {
    }
}
