package com.chr.schedule.esb.xml;

public enum JavaType {
    String(java.lang.String.class),
    Short(Short.class),
    Long(Long.class),
    Integer(java.lang.Integer.class),
    Date(java.util.Date.class),
    Boolean(java.lang.Boolean.class),
    Float(java.lang.Float.class),
    Double(java.lang.Double.class),
    ;
    JavaType(Class value){
        this.value=value;
       // this.value=value;
    }
    //private Class value;
    private Class value;

    public Class getValue() {
        return value;
    }

    public void setValue(Class value) {
        this.value = value;
    }
}
