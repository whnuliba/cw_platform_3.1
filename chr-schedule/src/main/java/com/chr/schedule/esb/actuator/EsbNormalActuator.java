package com.chr.schedule.esb.actuator;

import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.common.spc.CPKUtils;
import com.chr.common.spc.SPCConstant;
import com.chr.schedule.esb.EsbTask;
import com.chr.schedule.esb.utils.EsbMapperUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SpcActuator
 * 2022/10/24 11:01
 * 正太分布
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 * {key:1,points:[{step:3,point:{}}]}
 */
public class EsbNormalActuator implements EsbActuator {
    @Override
    public Object processor(EsbTask task, Map<String, Object> conf, Map<String, Object> data) throws Exception {
        try {
            String key = conf.containsKey("key") ? (String) conf.get("key") : "0";
            List<Map<String, Object>> mapList = conf.containsKey("points") ? (List<Map<String, Object>>) conf.get("points") : new ArrayList<>();
            Map<String, Object> _map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX + task.getId());
            if (_map == null)
                data.put(GLOBAL_TASK_PREFIX + task.getId(), new LinkedHashMap<>());
            int index = 1;
            for (Map<String, Object> item : mapList) {
                Map<String, Object> point = item.containsKey("point") ? (Map<String, Object>) item.get("point") : new LinkedHashMap<>();
                EsbMapperUtils.getMapValue(point, data, null);
                //获取规格上限
                //获取规格下限
                //获取数据集
                Double usl = point.containsKey("usl") ? Double.valueOf(point.get("usl")+"") : 0;//获取样本集合步长
                String _key = point.containsKey("key") ? (String) point.get("key") : ""+index;//获取样本集合步长
                String pn = point.containsKey("pn") ? (String) point.get("pn") : "";//获取样本集合步长
                String udf1 = point.containsKey("udf1") ? (String) point.get("udf1") : "";//获取样本集合步长
                String udf2 = point.containsKey("udf2") ? (String) point.get("udf2") : "";//获取样本集合步长
                String udf3 = point.containsKey("udf3") ? (String) point.get("udf3") : "";//获取样本集合步长
                List<Object> v = point.containsKey("data") ? (List<Object>) point.get("data") : new ArrayList<>();//获取样本集合步长
                //获取数据
                if (v instanceof List && ((List<?>) v).size() > 0) {
                    Object val = ((List<?>) v).get(0);
                    List<Double> doubles = new ArrayList<>();
                    if (val instanceof Number) {
                        if (val instanceof BigDecimal) {
                            ((List<?>) v).forEach(c -> doubles.add(((BigDecimal) c).doubleValue()));
                        } else if (!(val instanceof Double)) {
                            ((List<?>) v).forEach(c -> doubles.add(Double.valueOf(c.toString())));
                        } else if (val instanceof Double) {
                            ((List<?>) v).forEach(c -> doubles.add((Double) c));
                        }
                        Map<String, Object> gaussianMap = SPCConstant.gaussian(doubles);

                        Map<String, Object> $map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX + task.getId());
                        $map.put(GLOBAL_TASK_PREFIX + key + "_cpk_"+_key, gaussianMap);
                    }
                }
                index++;
            }
            ;
        } catch (Exception ex) {
            throw new ESBException(ex.getMessage());
        }
        return Result.ok(true);
    }
}
