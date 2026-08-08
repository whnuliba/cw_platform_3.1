package com.chr.common;

import com.alibaba.fastjson.JSON;
import com.chr.common.exception.BussinessException;
import com.chr.common.utils.LogUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.BeanUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author wanghao
 * @date 2021/1/21 13:06
 * VERSION 1.0
 */
public class MyObjectUtils {
    public static boolean isNumeric(String str){
        for(int i=str.length();--i>=0;){
            int chr=str.charAt(i);
            if(chr<48 || chr>57)
                return false;
        }
        return true;
    }
    public static String uuid(){
        return UUID.randomUUID().toString().replace("-","").toUpperCase();
    }
   public static List<ValueObject> getEnumList(Enum [] en){
       List<ValueObject> result = new ArrayList<>();
       try{
           for(Enum e :en){
               Method s = e.getDeclaringClass().getMethod("getName");
               Object name =  s.invoke(e);
               Method  s1 = e.getDeclaringClass().getMethod("getValue");
               Object value = s1.invoke(e);
               result.add(new ValueObject(name,value));
           }
       }catch (Exception ex){
           LogUtils.getInstance(MyObjectUtils.class).error("反射获取枚举错误");
       }
       return result;
   }


    public static <E extends  Enum> E  getEnumByValue(Class<E> clz ,String value){
        try {
            Method method =  clz.getDeclaredMethod("values");
            E [] lst = (E[]) method.invoke(null);
            if(lst ==null || lst.length==0)
                throw new BussinessException("枚举获取属性为空");
            for(Enum e :lst){
                Method s = e.getDeclaringClass().getMethod("getName");
                Object valueV  =  s.invoke(e);
                if(valueV!=null && valueV.equals(value))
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

    public static <E extends  Enum> E  getEnumByName(Class<E> clz ,String name){
        try {
            Method method =  clz.getDeclaredMethod("values");
            E [] lst = (E[]) method.invoke(null);
            if(lst ==null || lst.length==0)
                throw new BussinessException("枚举获取属性为空");
            for(Enum e :lst){
                Method s = e.getDeclaringClass().getMethod("getName");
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


    public static <E extends  Enum> E  getEnumByItemName(Class<E> clz ,String name){
        try {
            Method method =  clz.getDeclaredMethod("valueOf",String.class);
            E  e = (E) method.invoke(null,name);
            return e;
        }  catch (NoSuchMethodException e) {
            throw new BussinessException(e.getMessage());
        } catch (InvocationTargetException e) {
            throw new BussinessException(e.getMessage());
        } catch (IllegalAccessException e) {
            throw new BussinessException(e.getMessage());
        }
    }

    /**
     * 反序例化数组
     * @param val
     * @param cls
     * @return
     * @param <E>
     * @throws JsonProcessingException
     */
   public  static <E> List<E>  jkDeserializeArray(String val,Class<E> cls){
       ObjectMapper mapper = new ObjectMapper();
       JavaType javaType = mapper.getTypeFactory().constructCollectionType(List.class,cls);
       List<E> ob = null;
       try {
           ob = mapper.readValue(val,javaType);
       } catch (JsonProcessingException e) {
           throw new BussinessException("Deserialize Error "+e.getMessage());
       }
       return ob;
   }

    public  static <E> E  jkDeserialize(String val,Class<E> cls) {
        ObjectMapper mapper = new ObjectMapper();
        E ob = null;
        try {
            ob = mapper.readValue(val,cls);
        } catch (JsonProcessingException e) {
            throw new BussinessException("Deserialize Error "+e.getMessage());
        }
        return ob;
    }
    public  static String jdSerialize(Object val) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.writeValueAsString(val);
        } catch (JsonProcessingException e) {
            throw new BussinessException("Serialize Error "+e.getMessage());
        }
    }

    public static String serialize(Object obj){
        return JSON.toJSONString(obj);
    }
    public static <E> E  deserialize(String json,Class<E> clazz){
        try{
            return JSON.parseObject(json,clazz);
        }catch (Exception ex){
            LogUtils.getInstance(MyObjectUtils.class).error("反序列化失败");
        }
        return  null;
    }

    /**
     * 计算OCV的压降K值
     * @param v1 第一次OCV
     * @param v2 第二次OCV
     * @param date1 第一次OCV时间
     * @param date2 第二次OCV时间
     * @return
     */
    public static BigDecimal kValue(BigDecimal v1, BigDecimal v2, Date date1, Date date2){
        BigDecimal result = new BigDecimal(0);
       if(date1==null ||date2 ==null)
          return BigDecimal.valueOf(-99999);
       if(v1==null && v2==null)
           return BigDecimal.valueOf(-99999);
       long d1 = date1.getTime();
       long d2 = date2.getTime();
        BigDecimal dv  = v1.subtract(v2);
        BigDecimal ddd = BigDecimal.valueOf((double)(d2-d1)/(double)(1000*60*60));
       if(ddd.doubleValue()==0)
           return BigDecimal.valueOf(-99999);;
        result =  dv.divide(ddd,BigDecimal.ROUND_HALF_UP);
       return result;
    }

    public static void cloneBean(Object source,Object target){
        BeanUtils.copyProperties(source,target);
    }
}
