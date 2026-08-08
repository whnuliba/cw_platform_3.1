package com.cw.base.eo;

/**
 * @Author: wanghao
 * @Description: SqlWhere
 * @Date: Create in 17:50 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlWhere {
    private String column;
    private String condition;
    private Object value;

    public String getColumn() {
        return column;
    }

    public void setColumn(String column) {
        this.column = column;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public SqlWhere(String column, String condition, Object value) {
        this.column = column;
        this.condition = condition;
        this.value = value;
    }

    public SqlWhere() {
    }
}
