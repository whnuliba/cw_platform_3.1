package com.chr.common.result;

public enum ResponseStatus{
    SUCCESS(200,"访问成功"),
    INSUFFICIENT_PERMISSIONS(401,"权限不足"),
    ERROR(500,"系统内部错误");

    private int value;
    private String message;
    ResponseStatus(int value,String message){
        this.value=value;
        this.message=message;

    }

    public int getValue() {
        return value;
    }

    public String getMessage() {
        return message;
    }
}
