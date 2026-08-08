package com.chr.schedule.esb.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.chr.base.BaseUtil;
import com.chr.common.ParamsUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.ESBException;
import com.chr.common.exception.ESBRuntimeException;
import com.chr.common.result.Result;
import com.chr.common.utils.LogUtils;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className EsbMapperUtils
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/3 8:49
 */
public class EsbMapperUtils {
    public static Object getValue(JSONObject jsonObject, String keyStr) {
        //获取时间和UUID
        if(!keyStr.contains("|") && !keyStr.contains(":"))
        {
            if("esb_uuid".equals(keyStr))
                return BaseUtil.getUUID();
            if("esb_longid".equals(keyStr))
                return BaseUtil.getLongId();
            if("esb_datetime_str".equals(keyStr)){
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return dateFormat.format(new Date());
            }
            if("esb_datetime".equals(keyStr)){
                return new Date();
            }
        }
        //获取关键字符串
        String func = "";
        String eStr = "";
        if(keyStr.contains("|")){
            func = keyStr.substring(0,keyStr.indexOf("|"));
            keyStr = keyStr.substring(keyStr.indexOf("|")+1);
        }
        String key = keyStr;
        //扩展处
        if(StringUtil.isNoneEmpty(func) && !"toStr".equals(func))
            throw new ESBRuntimeException("函数"+func+"不存在");
        if(keyStr.contains(":")){
            key = keyStr.substring(0,keyStr.indexOf(":"));
            eStr = keyStr.substring(keyStr.indexOf(":")+1);
        }
        String defaultVal = null;
        String org_str = key;
        //最后一个字符串
        if(!StringUtil.isNoneEmpty(eStr)){
            if(key.contains("?")){
                key = org_str.substring(0,org_str.indexOf("?"));
                try {
                    defaultVal = org_str.substring(org_str.indexOf("?")+1);
                }catch (Exception ex){
                    defaultVal =null;
                }
            }
        }
        if(jsonObject!=null && jsonObject.containsKey(key)){
            if(!StringUtil.isNoneEmpty(eStr))
            {
                Object val = jsonObject.get(key);
                if(val instanceof Map || val instanceof List)
                    return JSON.toJSONString(val);
                else if(val instanceof Number|| val instanceof Boolean)
                    return val;
                return "\""+jsonObject.get(key)+"\"";
            }
            return getValue(jsonObject.getJSONObject(key),eStr);
        }
        if(!jsonObject.containsKey(key) && !org_str.contains("?"))
            throw new ESBRuntimeException("参数:"+key+"在总线环境上没有被找到，请确认参数是否存在");
        return defaultVal;
    }

    public static Object getValue(Map<String,Object> jsonObject, String keyStr, String sp,boolean isSer) {
        //获取时间和UUID
        if(!keyStr.contains("|") && !keyStr.contains(":"))
        {
            if("esb_uuid".equals(keyStr))
                return BaseUtil.getUUID();
            if("esb_longid".equals(keyStr))
                return BaseUtil.getLongId();
            if("esb_datetime_str".equals(keyStr)){
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return dateFormat.format(new Date());
            }
            if("esb_datetime".equals(keyStr)){
                return new Date();
            }
        }
        String func = "";
        String eStr = "";
        if(keyStr.contains("|")){
            func = keyStr.substring(0,keyStr.indexOf("|"));
            keyStr = keyStr.substring(keyStr.indexOf("|")+1);
        }
        String key = keyStr;
        //扩展处
        if(StringUtil.isNoneEmpty(func) && !"toStr".equals(func))
            throw new ESBRuntimeException("函数"+func+"不存在");
        if(keyStr.contains(":")){
            key = keyStr.substring(0,keyStr.indexOf(":"));
            eStr = keyStr.substring(keyStr.indexOf(":")+1);
        }
        String defaultVal = null;
        String org_str = key;
        //最后一个字符串
        if(!StringUtil.isNoneEmpty(eStr)){
            if(key.contains("?")){
                key = org_str.substring(0,org_str.indexOf("?"));
                try {
                    defaultVal = org_str.substring(org_str.indexOf("?")+1);
                }catch (Exception ex){
                    defaultVal =null;
                }
            }
        }


        if(jsonObject!=null && jsonObject.containsKey(key)){
            if(!StringUtil.isNoneEmpty(eStr)){
                Object val = jsonObject.get(key);
                if(val instanceof Map || val instanceof List){
                    if(!isSer)
                        return val;
                    return JSON.toJSONString(val);

                }
                else if(val instanceof Number || val instanceof Boolean)
                    return val;

                return sp+jsonObject.get(key)+sp;
            }
            return getValue((Map<String,Object>)jsonObject.get(key),eStr,sp,isSer);
        }
        if(!jsonObject.containsKey(key) && !org_str.contains("?"))
            throw new ESBRuntimeException("参数:"+key+"在总线环境上没有被找到，请确认参数是否存在");
        return defaultVal;
    }


    public static Object getValue(Map<String,Object> jsonObject, String keyStr,boolean isSer){
        //获取时间和UUID
        if(!keyStr.contains("|") && !keyStr.contains(":"))
        {
            if("esb_uuid".equals(keyStr))
                return BaseUtil.getUUID();
            if("esb_longid".equals(keyStr))
                return BaseUtil.getLongId();
            if("esb_datetime_str".equals(keyStr)){
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return dateFormat.format(new Date());
            }
            if("esb_datetime".equals(keyStr)){
                return new Date();
            }
        }
        String func = "";
        String eStr = "";
        if(keyStr.contains("|")){
            func = keyStr.substring(0,keyStr.indexOf("|"));
            keyStr = keyStr.substring(keyStr.indexOf("|")+1);
        }
        String key = keyStr;
        //扩展处
        if(StringUtil.isNoneEmpty(func) && !"toStr".equals(func))
            throw new ESBRuntimeException("函数"+func+"不存在");
        if(StringUtil.isNoneEmpty(func) && "toStr".equals(func))
            isSer = true;
        if(keyStr.contains(":")){
            key = keyStr.substring(0,keyStr.indexOf(":"));
            eStr = keyStr.substring(keyStr.indexOf(":")+1);
        }
        String defaultVal = null;
        String org_str = key;
        //最后一个字符串
        if(!StringUtil.isNoneEmpty(eStr)){
              if(key.contains("?")){
                  key = org_str.substring(0,org_str.indexOf("?"));
                  try {
                      defaultVal = org_str.substring(org_str.indexOf("?")+1);
                  }catch (Exception ex){
                      defaultVal =null;
                  }
              }
        }

        if(jsonObject!=null && jsonObject.containsKey(key)){
            if(!StringUtil.isNoneEmpty(eStr)){
                Object val = jsonObject.get(key);
                if(val instanceof Map || val instanceof List){
                    if(!isSer)
                        return val;
                    return JSON.toJSONString(val);

                }
                else if(val instanceof Number || val instanceof Boolean)
                    return val;
                return jsonObject.get(key);
            }
            return getValue((Map<String,Object>)jsonObject.get(key),eStr,isSer);
        }else {
            return defaultVal;
        }
    }

    public static void getMapValue(Map<String,Object> map,Map<String,Object> origin,String sp){
        if(map!=null && origin!=null){
            map.forEach((key,value)->{
                if(value instanceof Map){
                    getMapValue((Map<String, Object>) value,origin,sp);
                }else{
                    if(value!=null && ParamsUtils.isRefArg(value.toString(),null))
                    {
                        String keyStr = ParamsUtils.getArgStr(value.toString(),null);
                        if(sp==null){
                            //特针对既有列表又常规属性设计
                            Object v = getValue(origin,keyStr,false);
                            map.put(key,v==null?value:v);
                        }
                        else {
                            map.put(key,getValue(origin,keyStr,sp,false));
                        }
                    }
                }
            });

        }
    }

    public static void argsExpression (Map<String,Object> expr,Map<String,Object> variables,Map<String,Object> data) {

        //测试SpringEL解析器。
        //设置文字模板，其中#{}表示表达式的起止，#user是表达式字符串，表示引用一个变量。
        //String template = "#{#user}，早上好";
        //创建表达式解析器。
        try {
            ExpressionParser parser = new SpelExpressionParser();
            //通过evaluationContext.setVariable可以在上下文中设定变量。
            EvaluationContext context = new StandardEvaluationContext();
            EsbMapperUtils.getMapValue(variables, data, null);
            if(variables!=null)
                variables.forEach((k,v)->{
                    context.setVariable(k,v);
                });
            if(expr!=null)
                expr.forEach((k,v)->{
                    if(v==null)
                        return;
                    //解析表达式，如果表达式是一个模板表达式，需要为解析传入模板解析器上下文。
                    Expression expression = parser.parseExpression(v.toString(), new TemplateParserContext());
                    if (expression!=null)
                        expr.put(k,expression.getValue(context)) ;
                });
        }catch (Exception ex){
            throw new RuntimeException("el表达式错误");
        }

    }

}
