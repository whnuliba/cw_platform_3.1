package com.chr.common.exception;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GlobalExceptionDictionary
 * 2022/11/1 11:32
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class GlobalExceptionDictionary  {
    private static Map<String, Map<String,Object>> exceptionDictionary = new LinkedHashMap<>();
    public static Map<String, Object> getExceptionDictionary(String code) {
        if(exceptionDictionary.containsKey(code))
            return exceptionDictionary.get(code);
        return null;
    }

    public static String getExceptionDictionary(String code,String ln) {
        if(exceptionDictionary.containsKey(code) && exceptionDictionary.get(code).containsKey(ln))
            return exceptionDictionary.get(code).get(ln).toString();
        return null;
    }
    public static void setExceptionDictionary(String code, Map<String, Object> exception) {

        exceptionDictionary.put(code,exception);
    }

    public static void setExceptionDictionaryAll( Map<String,  Map<String,Object>> exception) {
        exceptionDictionary.putAll(exception);
    }
}
