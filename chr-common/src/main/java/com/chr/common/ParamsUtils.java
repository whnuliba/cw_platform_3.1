package com.chr.common;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Class ParamsUtils
 * @author: wanghao
 * @Date:2022/3/9 13:02
 * @Version 1.0
 */
public class ParamsUtils {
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


    public static Map<String,Object> analySql(String script, Map<String,Object> map) throws IOException {
        Map<String,Object> result = new HashMap<String,Object>();
        result.put("sql",script);
        if(map!=null && map.size()>0){
            String reg = "@\\{\\s*([a-zA-Z0-9_-]+)\\s*\\}";
            ObjectMapper om = new ObjectMapper();
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<Object> ls = new ArrayList<Object>();
            while (m.find()) {
                String key = m.group(1);
                if(map.containsKey(key)){
                    ls.add(map.get(key));
                    script=script.replace(m.group(),"?");
                }else {
                    ls.add(null);
                }
            }

            result.put("sql",script);
            result.put("params",ls);
            return result;
        }
        result.put("params",null);
        return result;
    }


    public static Map<String,Object> analyJoinSql(String script, Map<String,Object> map) throws IOException {
        Map<String,Object> result = new HashMap<String,Object>();
        result.put("sql",script);
        if(map!=null && map.size()>0){
            String reg = "@\\{\\s*([a-zA-Z0-9\\?\\|_-]+)\\s*\\}";
            ObjectMapper om = new ObjectMapper();
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<Object> ls = new ArrayList<Object>();
            while (m.find()) {
                String key = m.group(1);
                String func = "";
                if(key.contains("|")){
                    func = key.substring(0,key.indexOf("|"));
                    key = key.substring(key.indexOf("|")+1);
                }
                if("join_in".equals(func)){
                    Object arr = map.get(key);
                    if(arr!=null && arr instanceof List && ((List<Object>) arr).size()>0){
                        Object javaType = ((List<Object>) arr).get(0);
                        if(javaType instanceof String){
                            List<String> s = ((List<Object>) arr).stream().map(c->c.toString()).collect(Collectors.toList());
                            String join = "'"+String.join("','", s)+"'";
                            script=script.replace(m.group(),join);
                        }
                        if(javaType instanceof Number){
                            List<String> n = ((List<Object>) arr).stream().map(c->c.toString()).collect(Collectors.toList());
                            String join = String.join(",", n);
                            script=script.replace(m.group(),join);
                        }
                    }
                }else{
                    if(map.containsKey(key)){
                        ls.add(map.get(key));
                        script=script.replace(m.group(),"?");
                    }else {
                        ls.add(null);
                    }
                }
            }

            result.put("sql",script);
            result.put("params",ls);
            return result;
        }
        result.put("params",null);
        return result;
    }


    public static Map<String,Object> analyConcatSql(String script, Map<String,Object> map) throws IOException {
        Map<String,Object> result = new HashMap<String,Object>();
        result.put("sql",script);
        if(map!=null && map.size()>0){
            String reg = "@\\{\\s*([a-zA-Z0-9\\?_-]+)\\s*\\}";
            ObjectMapper om = new ObjectMapper();
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<Object> ls = new ArrayList<Object>();
            while (m.find()) {
                String key = m.group(1);
                if(map.containsKey(key)){
                    ls.add(map.get(key));
                    if(map.get(key) instanceof Number)
                        script=script.replace(m.group(),map.get(key)+"");
                    else
                        script=script.replace(m.group(),"'"+map.get(key)+"'");
                }else {
                    ls.add(null);
                }
            }

            result.put("sql",script);
            result.put("params",ls);
            return result;
        }
        result.put("params",null);
        return result;
    }


    public static Map<String,Object> analyConcatSqlNotParam(String script, List<Object> map) throws IOException {
        Map<String,Object> result = new HashMap<String,Object>();
        result.put("sql",script);
        if(map!=null && map.size()>0){
            String reg = "\\?";
            ObjectMapper om = new ObjectMapper();
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<Object> ls = new ArrayList<Object>();
            int i = 0;
            while (m.find()) {
                if(map.get(i) instanceof Number)
                    script=script.replace(m.group(),map.get(i)+"");
                else
                    script=script.replace(m.group(),"'"+map.get(i)+"'");
                i++;
            }

            result.put("sql",script);
            result.put("params",ls);
            return result;
        }
        result.put("params",null);
        return result;
    }


    public static String analyProperties(String script, Map<String,String> map) throws Exception {

        if(map!=null && map.size()>0){
            String reg = "@\\{\\s*([a-zA-Z0-9\\?_-]+)\\s*\\}";
            ObjectMapper om = new ObjectMapper();
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<Object> ls = new ArrayList<Object>();
            while (m.find()) {
                String key = m.group(1);
                if(map.containsKey(key)){
                    script=script.replace(m.group(),map.get(key));
                }else {
                   throw new Exception("不存在参数");
                }
            }
            return script;
        }
        throw new Exception("不存在参数");
    }


    public static boolean isRefArg(String refArgs, String reg)  {
        if(!StringUtil.isNoneEmpty(reg)){
            reg = "@\\{\\s*([a-zA-Z0-9\\?\\|:_-]+)\\s*\\}";
        }
        Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
        Matcher m = t.matcher(refArgs);
        boolean flag = false;
        while (m.find()){
            flag = true;
            break;
        }
        return flag;
    }
    public static String getArgStr(String refArgs, String reg){
        if(!StringUtil.isNoneEmpty(reg)){
             reg = "^@\\{\\s*([a-zA-Z0-9\\?\\|:_-]+)\\s*\\}$";
        }
        Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
        Matcher m = t.matcher(refArgs);
        String key =refArgs;
        while (m.find()) {
             key = m.group(1);
        }
        return key;
    }

    public static String parseArgsProperties(String script, Map<String,Object> map, BiFunction<Map<String,Object>, String, Object> func) throws Exception {

        if(map!=null && map.size()>0){
            String reg = "\"@\\s*\\{\\s*([a-zA-Z0-9\\?\\|:_-]+)\\s*\\}\\s*\"\\s*";
            ObjectMapper om = new ObjectMapper();
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<Object> ls = new ArrayList<Object>();
            while (m.find()) {
                String key = m.group(1);
                Object v = func.apply(map,key);
                String val = v==null?"":v.toString();
                script=script.replace(m.group(),val);
            }
            return script;
        }
        throw new Exception("不存在参数");
    }

    public static Object  priorityEval(String expr){
       char [] exprChar =  expr.toCharArray();
       //先找(
        int k = 0;

        for (int i =0;i<exprChar.length; i++){
           if(exprChar[i]=='(')
           {

           }
           else{

           }

        }
       return null;
    }


    public static String expressionParser(String script, Map<String,Object> map, BiFunction<Map<String,Object>, String, Object> func) throws Exception {

        //计算表达式，获取到表达式字符串
        if(map!=null && map.size()>0){
            String reg = "\"$\\s*\\{\\s*([a-zA-Z0-9\\|\\+\\?\\.\\*\\/\\s\\(\\):_-]+)\\s*\\}\\s*\"\\s*";
            ObjectMapper om = new ObjectMapper();
            Pattern t = Pattern.compile(reg,Pattern.CASE_INSENSITIVE);
            Matcher m = t.matcher(script);
            List<Object> ls = new ArrayList<Object>();
            while (m.find()) {
                String key = m.group(1);
                //去掉空格
                key = key.replace(" ","");
                Object v = func.apply(map,key);
                String val = v==null?"":v.toString();
                script=script.replace(m.group(),val);
            }
            return script;
        }
        throw new Exception("不存在参数");
    }

}
