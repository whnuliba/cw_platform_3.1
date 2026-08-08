package com.chr.common;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

/**
 * @author wanghao
 * @date 2021/6/26 9:22
 * VERSION 1.0
 */
public class StringUtil {
    public static boolean isNoneEmpty(String str){
        return StringUtils.isNoneBlank(str);
    }
    public static boolean isNoneEmpty(Long str){
        return null!=str;
    }
    public static String Object2Json(Object o){
        if(!(o instanceof String))
        {
            return JSON.toJSONString(o);
        }
        return o==null?null:o.toString();
    }
}
