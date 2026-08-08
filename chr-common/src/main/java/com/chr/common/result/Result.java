package com.chr.common.result;

import java.io.Serializable;

/**
 * @author wanghao
 * @date 2021/8/15 9:39
 * VERSION 1.0
 */
public class Result<T> implements Serializable {
    private boolean success;
    private String message;
    private T data;

    public Result() {
    }

    public Result(boolean success, String message, T t) {
        this.success = success;
        this.message = message;
        this.data = t;
    }

    public static <T> Result<T> success(T t){
        return new Result(false,"ok",t);
    }

    public static  Result success(){
        return new Result(false,"ok",null);
    }

    public static  Result failure(String  msg){
        return new Result(false,msg,null);
    }

    public static  Result failure(){
        return new Result(false,"failure",null);
    }
    public static  <E> Result<E> ok(boolean state){
        return new Result(state,null,null);
    }
    public static  Result ok(){
        return new Result(true,null,null);
    }
    public static  <E> Result<E> ok(boolean state,String message){
        return new Result(state,message,null);
    }
    public static <E> Result<E> ok(boolean state,String message,E e){
        return new Result(state,message,e);
    }
    public static <E> Result<E> ok(boolean state,E e){
        return new Result(state,null,e);
    }
    public static <E> Result<E> ok(E e){
        return new Result(true,"ok",e);
    }
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T t) {
        this.data = t;
    }
}
