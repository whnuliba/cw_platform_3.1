package com.chr.schedule.esb.actuator;

import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.common.spc.*;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SpcActuator
 * 2022/10/24 11:01
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 * {key:1,points:[{step:3,point:{}}]}
 *  * 1 判稳准则（只存在普通原因）
 *  *
 *  * 1）连续25点，无界外点；
 *  *
 *  * 2）连续35点，界外点数d≤1；
 *  *
 *  * 3）连续100点，界外点数d≤2。
 *  *
 *  * 2 判异准则（存在特殊原因）
 *  *
 *  * 常见的异常情况与模式有如下八种：
 *  *
 *  * 1）一点落在A区以外；
 *  *
 *  * 2）连续9点落在中心线的同侧；
 *  *
 *  * 3）连续6点递增或递减；
 *  *
 *  * 4）连续14点中相邻点上下交替；
 *  *
 *  * 5）连续3点中有2点落在中心线同侧的B区以外；
 *  *
 *  * 6）连续5点中有4点落在中心线同一侧的C区以外；
 *  *
 *  * 7）连续15点在C区中心线上下；
 *  *
 *  * 8）连续8点在中心线两侧而无一点在Ｃ区。
 *  *
 *  * 其中第1点表示点出界就判异——3σ方式，确定α0=0.27%，在实际使用中第1点一定要考虑到。
 *  *
 *  * 其余7点表示界内点排列不随机——第二类判异准则，在实际使用中可以考虑选取其中几个做为判异准则。
 */
public class EsbSpcActuator implements EsbActuator{
    @Override
    public Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> data) throws Exception {
        try {
            String key = conf.containsKey("key")? (String) conf.get("key") :"0";
            List<Map<String,Object>> mapList  = conf.containsKey("points")? (List<Map<String, Object>>) conf.get("points") :new ArrayList<>();
            Map<String,Object> _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX+task.getId());
            if(_map==null)
                data.put(GLOBAL_TASK_PREFIX+task.getId(),new LinkedHashMap<>());
            int index = 0;
            for (Map<String, Object> item : mapList) {


                //判断是否存在规则
                List<Map<String,Object>> ruleEnables =  item.containsKey("rules")?(List<Map<String,Object>>)item.get("rules"):new ArrayList<Map<String,Object>>();

                Integer step = item.containsKey("step")? (Integer) item.get("step") :1;//获取样本集合步长
                Integer dataSize = item.containsKey("dataSize")? (Integer) item.get("dataSize") :100;//获取样本集合步长
                String spc_type = item.containsKey("spc_type")? (String) item.get("spc_type") :"xbr";
                Double ucl = item.containsKey("ucl")? Double.valueOf(item.get("ucl")+"") :0;
                Double lcl = item.containsKey("lcl")?Double.valueOf(item.get("lcl")+"")  :0;
                Double cl = item.containsKey("cl")? Double.valueOf(item.get("cl")+"")  :0;
                //only_rule
                Boolean only_rule = item.containsKey("only_rule")? (Boolean) item.get("only_rule") :false;
                Map<String,Object> spc_params = item.containsKey("spc_params")? (Map<String, Object>)item.get("spc_params"):new LinkedHashMap<>();
                if(spc_params!=null && spc_params.size()>0){
                     EsbMapperUtils.getMapValue(spc_params,data,null);
                     step = spc_params.containsKey("step")? (Integer) spc_params.get("step") :step;//获取样本集合步长
                     dataSize = spc_params.containsKey("dataSize")? (Integer) spc_params.get("dataSize") :dataSize;//获取样本集合步长
                     spc_type = spc_params.containsKey("spc_type")? (String) spc_params.get("spc_type") :spc_type;
                     ucl = spc_params.containsKey("ucl")? Double.valueOf(spc_params.get("ucl")+"") :ucl;
                     lcl = spc_params.containsKey("lcl")?Double.valueOf(spc_params.get("lcl")+"")  :lcl;
                     cl = spc_params.containsKey("cl")? Double.valueOf(spc_params.get("cl")+"")  :cl;
                     only_rule = item.containsKey("only_rule")? (Boolean) item.get("only_rule") :only_rule;
                }

                Map<String,Object> point =  item.containsKey("point")? (Map<String, Object>) item.get("point") :new LinkedHashMap<>();
                Map<String,Object> fields =  item.containsKey("fields")? (Map<String, Object>) item.get("fields") :new LinkedHashMap<>();
                EsbMapperUtils.getMapValue(point,data,null);
                for (Map.Entry<String, Object> entry : point.entrySet()) {
                    String k = entry.getKey();
                    Object v = entry.getValue();
                    if (v instanceof List && ((List<?>) v).size() > 0) {
                        //Object val = ((List<?>) v).get(0);
                        List<Double> doubles = new ArrayList<>();

                        ((List<?>) v).forEach(d->{
                            if (d instanceof BigDecimal) {
                                doubles.add(((BigDecimal) d).doubleValue());
                            } else if (!(d instanceof Double)) {
                                doubles.add((Double.valueOf(d.toString())));
                            } else if (d instanceof Double) {
                                doubles.add(((Double) d));
                            }else if(d instanceof Integer){
                                doubles.add(((Integer) d).doubleValue());
                            }else if(d instanceof Float)
                            {
                                doubles.add(((Float) d).doubleValue());
                            } else if (d instanceof String) {
                                try {
                                    doubles.add(Double.parseDouble((String)d));
                                }catch (Exception ex){

                                }
                            }else if(d instanceof Number){
                                doubles.add(((Number)d).doubleValue());
                            }
                        });

                        if (doubles.size()>0) {
//                            if (val instanceof BigDecimal) {
//                                ((List<?>) v).forEach(c -> doubles.add(((BigDecimal) c).doubleValue()));
//                            } else if (!(val instanceof Double)) {
//                                ((List<?>) v).forEach(c -> doubles.add((Double.valueOf(c.toString()))));
//                            } else if (val instanceof Double) {
//                                ((List<?>) v).forEach(c -> doubles.add(((Double) c)));
//                            }
                            //判断是否已经给定上下限

                            boolean isLimit =false;
                            BigDecimal blcl = new BigDecimal(Math.abs(cl-lcl));
                            BigDecimal bucl = new BigDecimal(Math.abs(ucl-cl));
                            double dbucl = bucl.setScale(5,BigDecimal.ROUND_HALF_UP).doubleValue();
                            double dblcl = blcl.setScale(5,BigDecimal.ROUND_HALF_UP).doubleValue();


                            if(Double.compare(ucl,cl)!=0 && Double.compare(cl,lcl)!=0 && Double.compare(dbucl,dblcl)==0){
                                isLimit = true;
                            }
                            if(!only_rule){
                                if(!isLimit){
                                    spcCalc(spc_type, key, k, step, dataSize,doubles, task, data,fields,ruleEnables);
                                }else
                                    spcCalc(ucl,lcl,cl,spc_type, key, k, step, dataSize,doubles, task, data,fields,ruleEnables);
                            }else {
                                Map<String,String> rules = SPCConstant.getSpcRule(ucl,lcl,cl,doubles,ruleEnables);
                                Map<String, Object> $map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX + task.getId());
                                Map<String,Object> ruleData = new LinkedHashMap<>();
                                ruleData.put("dataSet",doubles);
                                ruleData.put("ucl",ucl);
                                ruleData.put("lcl",lcl);
                                ruleData.put("cl",cl);
                                ruleData.put("message",rules);
                                ruleData.putAll(fields);
                                $map.put(GLOBAL_TASK_PREFIX + key + "_rule_" + k, ruleData);
                            }

                        }
                    }
                }
                index++;
            }
            //获取需要
        }catch (Exception ex){
            throw new ESBException(ex.getMessage());
        }
        return Result.ok(true);
    }

    private void spcCalc(String spc_type,
                         String key,
                         String k,
                         int step,
                         int dataSize,
                         List<Double> doubles,
                         EsbTask task,
                         Map<String, Object> data,
                         Map<String,Object> item,
                         List<Map<String,Object>> ruleEnables){
        SPC_R spc_r = null;
        SPC_X spc_x = null;

        SPC_S spc_s = null;
        SPC_X spc_sx = null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String, Object> $map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX + task.getId());

            if ("xbr".equals(spc_type.toLowerCase())) {
                spc_r = SPCUtils.spcR(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                spc_x = SPCUtils.spcX(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcxMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_x), Map.class);
                Map<String, Object> spcrMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_r), Map.class);
                //区域计算
                spcxMap.putAll(item);
                spcrMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_x_" + k, spcxMap);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_r_" + k, spcrMap);
            } else if ("xr".equals(spc_type.toLowerCase())) {
                spc_x = SPCUtils.spcX(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcxMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_x), Map.class);
                spcxMap.putAll(spcxMap);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_x_" + k, spcxMap);
            } else if ("r".equals(spc_type.toLowerCase())) {
                spc_r = SPCUtils.spcR(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcrMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_r), Map.class);
                spcrMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_r_" + k, spcrMap);
            } else if ("xbs".equals(spc_type.toLowerCase())) {
                spc_s = SPCUtils.spcS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                spc_sx = SPCUtils.spcXS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_s), Map.class);
                Map<String, Object> spcxsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_sx), Map.class);
                //区域计算
                spcxsMap.putAll(item);
                spcxsMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_s_" + k, spcsMap);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_sx_" + k, spcxsMap);
            } else if ("xs".equals(spc_type.toLowerCase())) {
                spc_sx = SPCUtils.spcXS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcxsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_sx), Map.class);
                spcxsMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_sx_" + k, spcxsMap);
            } else if ("s".equals(spc_type.toLowerCase())) {
                spc_s = SPCUtils.spcS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_s), Map.class);
                spcsMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_s_" + k, spcsMap);
            }

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }


    private void spcCalc(double ucl,double lcl,double cl,String spc_type,String key,String k,int step,int dataSize,List<Double> doubles,EsbTask task, Map<String, Object> data, Map<String,Object> item, List<Map<String,Object>> ruleEnables){
        SPC_R spc_r = null;
        SPC_X spc_x = null;

        SPC_S spc_s = null;
        SPC_X spc_sx = null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String, Object> $map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX + task.getId());

            if ("xbr".equals(spc_type.toLowerCase())) {
                spc_r = SPCUtils.judgeR(ucl,lcl,cl,step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                spc_x = SPCUtils.judgeX(ucl,lcl,cl,step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcxMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_x), Map.class);
                Map<String, Object> spcrMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_r), Map.class);
                //区域计算
                spcxMap.putAll(item);
                spcrMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_x_" + k, spcxMap);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_r_" + k, spcrMap);
            } else if ("x".equals(spc_type.toLowerCase())) {
                spc_x = SPCUtils.judgeX(ucl,lcl,cl,step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcxMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_x), Map.class);
                spcxMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_x_" + k, spcxMap);
            } else if ("r".equals(spc_type.toLowerCase())) {
                spc_r = SPCUtils.judgeR(ucl,lcl,cl,step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcrMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_r), Map.class);
                spcrMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_r_" + k, spcrMap);
            } else if ("xbs".equals(spc_type.toLowerCase())) {
                spc_s = SPCUtils.judgeS(ucl,lcl,cl,step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                spc_sx = SPCUtils.judgeX(ucl,lcl,cl,step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_s), Map.class);
                Map<String, Object> spcxsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_sx), Map.class);
                //区域计算
                spcxsMap.putAll(item);
                spcxsMap.putAll(item);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_s_" + k, spcsMap);
                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_sx_" + k, spcxsMap);
            }else if ("s".equals(spc_type.toLowerCase())) {
                spc_s = SPCUtils.judgeS(ucl,lcl,cl,step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                Map<String, Object> spcsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_s), Map.class);
                spcsMap.putAll(item);

                $map.put(GLOBAL_TASK_PREFIX + key + "_spc_s_" + k, spcsMap);
            }

        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }
}
