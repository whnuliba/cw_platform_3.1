package com.chr.common;

import com.chr.common.exception.BussinessException;

public class Assert {
    public static void notNull(Object arg,String message){
        if(arg==null)
            throw new BussinessException(message);
    }

    public static void notEmpty(Object arg,String message){
        if(arg==null)
            throw new BussinessException(message);
        if(arg instanceof String && !StringUtil.isNoneEmpty(arg.toString()))
            throw new BussinessException(message);
    }
    public static void isNull(Object arg,String message){
        if(arg!=null)
            throw new BussinessException(message);
    }

    public static void notNumber(Object arg,String message){
        if(arg==null)
            throw new BussinessException(message);
        if(!MyObjectUtils.isNumeric(arg.toString())){
            throw new BussinessException(message);
        }
    }

    public static void isNumber(Object arg,String message){
        if(arg==null)
            throw new BussinessException(message);
        if(MyObjectUtils.isNumeric(arg.toString())){
            throw new BussinessException(message);
        }
    }
}
