package com.chr.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Class ClassUtil
 * @author: wanghao
 * @Date:2022/3/8 8:16
 * @Version 1.0
 */
public class ClassUtil {
    public static Field[] getAllFields(Class<?> clazz) {
        List<Field> fieldList = new ArrayList<>();
        while (clazz != null){
            fieldList.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredFields())));
            clazz = clazz.getSuperclass();
        }
        Field[] fields = new Field[fieldList.size()];
        return fieldList.toArray(fields);
    }
    public static Method[] getAllMethod(Class<?> clazz){
        List<Method> methods = new ArrayList<>();
        while (clazz != null){
            methods.addAll(new ArrayList<>(Arrays.asList(clazz.getDeclaredMethods())));
            clazz = clazz.getSuperclass();
        }
        Method [] mts = new Method[methods.size()];
        return methods.toArray(mts);
    }
    //字符串或者属性转驼峰命名
    public static String StrConvertHump(String src){
        if(src==null || "".equals(src.trim()))
            return src;
        String result = "";
        if(src.indexOf("_")>-1){
            String [] strs = src.split("_");
            StringBuilder sb = new StringBuilder();
            for (int i =0;i<strs.length;i++){
                if(i==0) {
                    sb.append(firstConvertLower(strs[i]));
                    continue;
                }
                sb.append(firstConvertUpper(strs[i]));
            }
            result = sb.toString();
        }else{
            result = src;
        }
       return  result;
    }

    public static String ConvertUpper(String src){
        if(src==null || "".equals(src.trim()))
            return src;
         src = StrConvertHump(src);
         String first   = src.substring(0,1);
         String last = src.substring(1);
        return first.toUpperCase()+last;
    }

    public static String ConvertLower(String src){
        if(src==null || "".equals(src.trim()))
            return src;
        src = StrConvertHump(src);
        String first   = src.substring(0,1);
        String last = src.substring(1);
        return first.toLowerCase()+last;
    }


    //首写字母转大写
    public static String firstConvertUpper(String src){
        if(src==null || "".equals(src.trim()))
            return src;
        src =src.toLowerCase();
        String first = src.substring(0,1);
        String last = src.substring(1);
        return first.toUpperCase()+last;
    }

    //首写字母转大写
    public static String firstConvertLower(String src){
        if(src==null || "".equals(src.trim()))
            return src;
        return src.toLowerCase();
    }

}
