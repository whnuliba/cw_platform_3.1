package com.chr.data.mongodb;

public class MdQuery {


    private String field;
    private String regex;
    private Object value;
    private String logic=MdLogic.AND;
    private String  cond;
    private String dataType;

    public MdQuery() {
    }

    public MdQuery(String field, Object value) {
        this.field = field;
        this.value = value;
    }

    public MdQuery(String field, String regex, Object value, String logic, String cond) {
        this.field = field;
        this.regex = regex;
        this.value = value;
        this.logic = logic;
        this.cond = cond;
    }

    public String getRegex() {
        return regex;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }


    public String getLogic() {
        return logic;
    }

    public void setLogic(String logic) {
        this.logic = logic;
    }

    public String getCond() {
        return cond;
    }

    public void setCond(String cond) {
        this.cond = cond;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
}
