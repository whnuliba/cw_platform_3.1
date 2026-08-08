package com.chr.schedule.esb.actuator;

import com.chr.common.exception.ESBException;
import com.chr.common.result.Result;
import com.chr.common.spc.CPKUtils;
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
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 * {key:1,points:[{step:3,point:{}}]}
 */
public class EsbCpkActuator implements EsbActuator {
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
                String e_no = point.containsKey("e_no") ? (String) point.get("e_no") : "";//获取样本集合步长
                String pn = point.containsKey("pn") ? (String) point.get("pn") : "";//获取样本集合步长
                String udf1 = point.containsKey("udf1") ? (String) point.get("udf1") : "";//获取样本集合步长
                String udf2 = point.containsKey("udf2") ? (String) point.get("udf2") : "";//获取样本集合步长
                String udf3 = point.containsKey("udf3") ? (String) point.get("udf3") : "";//获取样本集合步长
                Double lsl = point.containsKey("lsl") ? Double.valueOf(point.get("lsl")+"") : 0;//获取样本集合步长
                List<Object> v = point.containsKey("data") ? (List<Object>) point.get("data") : new ArrayList<>();//获取样本集合步长
                //获取数据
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
//                        if (val instanceof BigDecimal) {
//                            ((List<?>) v).forEach(c -> doubles.add(((BigDecimal) c).doubleValue()));
//                        } else if (!(val instanceof Double)) {
//                            ((List<?>) v).forEach(c -> doubles.add(Double.valueOf(c.toString())));
//                        } else if (val instanceof Double) {
//                            ((List<?>) v).forEach(c -> doubles.add((Double) c));
//                        }
                        Map<String, Object> spcxMap = new LinkedHashMap<>();
                        spcxMap.put("equipment",e_no);
                        spcxMap.put("pn",pn);
                        spcxMap.put("udf1",udf1);
                        spcxMap.put("udf2",udf2);
                        spcxMap.put("udf3",udf3);
                        spcxMap.put("cpk", CPKUtils.getCpk(usl, lsl, doubles));
                        spcxMap.put("sigma", CPKUtils.sigma(doubles));
                        spcxMap.put("cp", CPKUtils.cp(usl, lsl, doubles));
                        spcxMap.put("k", CPKUtils.k(usl, lsl, doubles));
                        spcxMap.put("cpl", CPKUtils.cpl(usl, lsl, doubles));
                        spcxMap.put("cpu", CPKUtils.cpu(usl, lsl, doubles));
                        spcxMap.put("mean",CPKUtils.calcMean(doubles));
                        Map<String, Object> $map = (Map<String, Object>) data.get(GLOBAL_TASK_PREFIX + task.getId());
                        $map.put(GLOBAL_TASK_PREFIX + key + "_cpk_"+_key, spcxMap);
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
