package com.chr.schedule.esb.actuator;

import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.common.spc.SPCUtils;
import com.chr.common.spc.SPC_R;
import com.chr.common.spc.SPC_S;
import com.chr.common.spc.SPC_X;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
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
public class EsbSpcXActuator implements EsbActuator{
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
                Integer step = item.containsKey("step")? (Integer) item.get("step") :2;//获取样本集合步长
                Integer dataSize = item.containsKey("dataSize")? (Integer) item.get("dataSize") :100;//获取样本集合步长
                String spc_type = item.containsKey("spc_type")? (String) item.get("spc_type") :"xbr";
                //判断是否存在规则
                List<Map<String,Object>> ruleEnables =  item.containsKey("rules")?(List<Map<String,Object>>)item.get("rules"):new ArrayList<Map<String,Object>>();

                Map<String,Object> point =  item.containsKey("point")? (Map<String, Object>) item.get("point") :new LinkedHashMap<>();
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
                                    doubles.add(Double.valueOf(((String)d)));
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
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_x_" + k, spcxMap);
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_r_" + k, spcrMap);
                                } else if ("xr".equals(spc_type.toLowerCase())) {
                                    spc_x = SPCUtils.spcX(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                                    Map<String, Object> spcxMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_x), Map.class);
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_x_" + k, spcxMap);
                                } else if ("r".equals(spc_type.toLowerCase())) {
                                    spc_r = SPCUtils.spcR(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                                    Map<String, Object> spcrMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_r), Map.class);
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_r_" + k, spcrMap);
                                } else if ("xbs".equals(spc_type.toLowerCase())) {
                                    spc_s = SPCUtils.spcS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                                    spc_sx = SPCUtils.spcXS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                                    Map<String, Object> spcsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_s), Map.class);
                                    Map<String, Object> spcxsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_sx), Map.class);
                                    //区域计算
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_s_" + k, spcsMap);
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_sx_" + k, spcxsMap);
                                } else if ("xs".equals(spc_type.toLowerCase())) {
                                    spc_sx = SPCUtils.spcXS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                                    Map<String, Object> spcxsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_sx), Map.class);
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_sx_" + k, spcxsMap);
                                } else if ("s".equals(spc_type.toLowerCase())) {
                                    spc_s = SPCUtils.spcS(step, dataSize <= 0 ? 100 : dataSize, doubles,ruleEnables);
                                    Map<String, Object> spcsMap = objectMapper.readValue(objectMapper.writeValueAsString(spc_s), Map.class);
                                    $map.put(GLOBAL_TASK_PREFIX + key + "_spc_s_" + k, spcsMap);
                                }

                            } catch (JsonProcessingException e) {
                                throw new RuntimeException(e);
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
}
