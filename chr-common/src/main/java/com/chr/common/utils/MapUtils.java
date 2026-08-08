package com.chr.common.utils;

import com.chr.common.StringUtil;

import java.util.Map;

/**
 * @Author: wanghao
 * @Description: MapUtils
 * @Date: Create in 18:52 2024/4/17
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class MapUtils {
    public static boolean hasKey(Map<Object,Object> map,Object key){
        if(map.containsKey(key)) return true;
        return false;
    }
    public static boolean hasValue(Map<Object,Object> map,Object value){
        if(!map.containsKey(value) || map.get(value)==null || !StringUtil.isNoneEmpty(map.get(value).toString()))
            return false;
        return true;
    }
    public static boolean emptyValue(Map<Object,Object> map,Object value){
        if( map.containsKey(value) && map.get(value)!=null && !StringUtil.isNoneEmpty(map.get(value).toString()))
            return true;
        return false;
    }
    public static boolean nullValue(Map<Object,Object> map,Object value){
        if(map.containsKey(value) && map.get(value)==null)
            return true;
        return false;
    }

    public static boolean hasStringKey(Map<String,Object> map,Object key){
        if(map.containsKey(key)) return true;
        return false;
    }
    public static boolean hasValueByStringKey(Map<String,Object> map,Object value){
        if(!map.containsKey(value) || map.get(value)==null || !StringUtil.isNoneEmpty(map.get(value).toString()))
            return false;
        return true;
    }
    public static boolean emptyValueByStringKey(Map<String,Object> map,Object value){
        if( map.containsKey(value) && map.get(value)!=null && !StringUtil.isNoneEmpty(map.get(value).toString()))
            return true;
        return false;
    }
    public static boolean nullValueByStringKey(Map<String,Object> map,Object value){
        if(map.containsKey(value) && map.get(value)==null)
            return true;
        return false;
    }
}
