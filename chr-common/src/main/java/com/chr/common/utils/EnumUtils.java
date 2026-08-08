package com.chr.common.utils;

import com.chr.common.exception.BussinessException;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * @Author: wanghao
 * @Description: EnumUtils
 * @Date: Create in 14:36 2024/4/17
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class EnumUtils {
    public static <E extends  Enum> E  getEnumByName(Class<E> clz ,String name){
        try {
            Method method =  clz.getDeclaredMethod("values");
            E [] lst = (E[]) method.invoke(null);
            if(lst ==null || lst.length==0)
                throw new BussinessException("枚举获取属性为空");
            for(Enum e :lst){
                Method s = e.getDeclaringClass().getMethod("name");
                Object nameV  =  s.invoke(e);
                if(nameV!=null && nameV.equals(name))
                    return (E) e;
            }
        }  catch (NoSuchMethodException e) {
            throw new BussinessException(e.getMessage());
        } catch (InvocationTargetException e) {
            throw new BussinessException(e.getMessage());
        } catch (IllegalAccessException e) {
            throw new BussinessException(e.getMessage());
        }
        return null;
    }

}
