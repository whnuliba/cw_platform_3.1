package com.chr.utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Class ParamsUtils
 * @author: wanghao
 * @Date:2022/3/9 13:02
 * @Version 1.0
 */
public class DbParamsUtils {
    /**
     * 脚本为数据库的执行脚本 select * from dual where a=#{name}
     * param为需要解析的参数{name:value}
     * */
    public static Map<String,Object> analySql(String script, String params) throws IOException {
        Map<String,Object> result = new HashMap<String,Object>();
        result.put("sql",script);
        if(params != null && !params.trim().equals("")){
            String reg = "@\\{\\s*([a-zA-Z0-9_-]+)\\s*\\}";
            ObjectMapper om = new ObjectMapper();
            Map<String,String> map = om.readValue(params,Map.class);
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<String> ls = new ArrayList<String>();
            while (m.find()) {
                String key = m.group(1);
                if(map.containsKey(key)){
                    ls.add(map.get(key));
                    script=script.replace(m.group(),"?");
                }
            }

            result.put("sql",script);
            result.put("params",ls);
            return result;
        }
        result.put("params",null);
        return result;
    }
}
