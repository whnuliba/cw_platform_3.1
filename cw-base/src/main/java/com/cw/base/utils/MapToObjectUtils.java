package com.cw.base.utils;

import com.chr.common.StringUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: wanghao
 * @Description: MapToObjectUtils
 * @Date: Create in 10:04 2023/12/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class MapToObjectUtils {
    public static <E> List<E> mapper(List<Map<String,Object>> maps, Class<E> clazz){
        try {
            if (maps==null || maps.size()==0)
                return new ArrayList<>();
            List<Map<String,Object>> dataList =  new ArrayList<>();
            maps.forEach(map->{
                Map<String,Object> data  = new HashMap<>();
                map.forEach((k,v)->{
                    String fi =parseHump(k);
                    if(!StringUtil.isNoneEmpty(fi))
                        return;
                    data.put(fi,v);
                });
                dataList.add(data);
            });

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
            String json = objectMapper.writeValueAsString(dataList);
            JavaType javaType = objectMapper.getTypeFactory().constructParametricType(List.class,clazz);
            List<E> eList =  objectMapper.readValue(json, javaType);
            return eList;
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static <E> E mapper(Map<String,Object> map,Class<E> clazz){
        try {
            if(map==null || map.size()==0)
                return null;
            Map<String,Object> data =  new HashMap<>();
            map.forEach((k,v)->{
                String fi =parseHump(k);
                if(!StringUtil.isNoneEmpty(fi))
                    return;
                data.put(fi,v);
            });
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
            String json = objectMapper.writeValueAsString(data);
            E e = objectMapper.readValue(json,clazz);
            return e;
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private static void getParentFields(List<Field> fields,Class cls){
        Field [] fds = cls.getDeclaredFields();
        if(fds!=null && fds.length>0){
            fields.addAll(Arrays.asList(fds));
        }
        Class C = cls.getSuperclass();
        if(C!=null){
            getParentFields(fields,C);
        }
    }
    private static void getParentMethods(List<Method> methods, Class cls){
        Method [] fds = cls.getDeclaredMethods();
        if(fds!=null && fds.length>0){
            methods.addAll(Arrays.asList(fds));
        }
        Class C = cls.getSuperclass();
        if(C!=null){
            getParentMethods(methods,C);
        }
    }
    public static List<Map<String,Object>> objectsToUpperCaseMaps(List objectList ){
        List<Map<String,Object>> list = new ArrayList<>();
        objectList.forEach(c->{
            Map<String,Object> map =  objectToUpperCaseMap(c);
            list.add(map);
        });
        return list;
    }
    public static List<Map<String,Object>> objectsToUpperCaseMaps(List objectList,boolean isNull){
        List<Map<String,Object>> list = new ArrayList<>();
        objectList.forEach(c->{
            Map<String,Object> map =  objectToUpperCaseMap(c,isNull);
            list.add(map);
        });
        return list;
    }
    public static Map<String,Object> objectToUpperCaseMap(Object obj){
        return objectToUpperCaseMap(obj,true);
    }
    public static Map<String,Object> objectToUpperCaseMap(Object obj,boolean isNull){
        Map<String,Object> map = new HashMap<>();
        List<Field> fields = new ArrayList<>();
        List<Method> methods = new ArrayList<>();
        Class C = obj.getClass();
        getParentFields(fields,C);
        getParentMethods(methods,C);
        Map<String,Method> methodMap = methods.stream().collect(Collectors.toMap(c->c.getName(),c->c,(k1,k2)->k2));
        //Map<String,Field> fieldMap = fields.stream().collect(Collectors.toMap(c->c.getName(),c->c,(k1,k2)->k2));
        //实现驼峰转大写+下划线，整个单词都是大写就不需要转换
        Map<String,String> humpMapper = new HashMap<>();
        fields.forEach(fd->{
            String name = fd.getName();
            StringBuilder stringBuilder = new StringBuilder();
            //全部是小写或大写+数字
            boolean isAllUpperCase = true;
            boolean isAllLowerCase = true;
            for (int i=0;i<name.length();i++){
                char chr= name.charAt(i);
                if(Character.isUpperCase(chr))
                {
                    isAllLowerCase = false;
                    stringBuilder.append("_"+chr);
                    continue;
                }
                else if(Character.isLowerCase(chr))
                    isAllUpperCase = false;
                stringBuilder.append(chr);
            }
            String keyStr ="";
            if(isAllUpperCase){
                keyStr = name;
            }
            else if(isAllLowerCase){
                keyStr = name.toUpperCase();
            }
            else
                keyStr = stringBuilder.toString().toUpperCase();
            humpMapper.put(name,keyStr);
        });

        humpMapper.forEach((k,v)->{
            String methodName = "get"+String.valueOf(k.charAt(0)).toUpperCase()+k.substring(1);
            if(methodMap.containsKey(methodName)){
                Method method = methodMap.get(methodName);
                try {
                    Object o =method.invoke(obj);
                    if(isNull){
                        map.put(v, o);
                    }else{
                        if(o!=null)
                            map.put(v, o);
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                } catch (InvocationTargetException e) {
                    throw new RuntimeException(e);
                }

            }
        });
        return map;
    }
    public static String startUpper(String key){
        if(!StringUtil.isNoneEmpty(key))
            return "";
        if(key.length()==1)
            return key.toUpperCase();
        return key.substring(0,1).toUpperCase() + key.substring(1);
    }
    public static String parseHump(String field){
        if(!StringUtil.isNoneEmpty(field))
            return "";
        String [] arr = field.split("_");
        StringBuilder stringBuilder = new StringBuilder();
        for (int i=0;i<arr.length;i++) {
            if(!StringUtil.isNoneEmpty(arr[i]))
                continue;
            if(i==0)
            {
                stringBuilder.append(arr[i].toLowerCase());
                continue;
            }
            stringBuilder.append(arr[i].substring(0,1).toUpperCase());
            if(arr[i].length()>1)
                stringBuilder.append(arr[i].substring(1).toLowerCase());
        }
        return stringBuilder.toString();
    }
}
