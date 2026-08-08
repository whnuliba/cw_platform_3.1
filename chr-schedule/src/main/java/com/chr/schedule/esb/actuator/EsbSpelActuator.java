package com.chr.schedule.esb.actuator;

import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @description: some desc
 * @className EsbSpelActuator
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/8 12:32
 */
public class EsbSpelActuator implements EsbActuator{
    @Override
    public Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> data) throws Exception {


        //测试SpringEL解析器。
        //设置文字模板，其中#{}表示表达式的起止，#user是表达式字符串，表示引用一个变量。
        //String template = "#{#user}，早上好";
        //创建表达式解析器。
        try {
            String key = conf.containsKey("key")? (String) conf.get("key") :"0";

            ExpressionParser parser = new SpelExpressionParser();
            //通过evaluationContext.setVariable可以在上下文中设定变量。
            EvaluationContext context = new StandardEvaluationContext();

            if(conf.containsKey("variables") && conf.get("variables")!=null && (conf.get("variables") instanceof Map))
            {
                Map<String,Object> variables = (Map<String, Object>) conf.get("variables");
                EsbMapperUtils.getMapValue(variables, data, null);
                variables.forEach((k,v)->{
                    context.setVariable(k,v);
                });
            }
            if(conf.containsKey("el") && conf.get("el")!=null && (conf.get("el") instanceof Map))
            {
                Map<String,Object> els = (Map<String, Object>) conf.get("el");
                els.forEach((k,v)->{
                    if(v==null)
                        return;
                    //解析表达式，如果表达式是一个模板表达式，需要为解析传入模板解析器上下文。
                    Expression expression = parser.parseExpression(v.toString(), new TemplateParserContext());
                    if (expression!=null)
                        els.put(k,expression.getValue(context)) ;
                });

                Map<String,Object> _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
                if(_map==null)
                    data.put(GLOBAL_TASK_PREFIX+task.getId(),new LinkedHashMap<>());
                _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
                _map.put(GLOBAL_TASK_PREFIX + key.toString(), els);
            }
            return Result.ok(true);
        }catch (Exception ex){
            throw new ESBException("el表达式错误"+ex.getMessage());
        }

    }
}
