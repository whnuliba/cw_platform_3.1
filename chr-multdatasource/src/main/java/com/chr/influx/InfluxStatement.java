package com.chr.influx;

import com.influxdb.query.FluxTable;

import java.util.List;
import java.util.Map;

/**
 * @Class InfluxStatement
 * @author: wanghao
 * @Date:2022/9/15 13:08
 * @Version 1.0
 */
public interface InfluxStatement {

    List<Map<String,Object>> fluxQuery(String fluxQl);
    void write(String data);
    void writePojo(Object data);
    List<Map<String,Object>> QueryV1(String command);
    void insertV1(Map<String, String> tags, Map<String, Object> fields,String measurement);
    void insertBatchByRecords(List<?> records);
    void insertBatchByPoints(List<?> records);

    void insertBatchByPoints(List<InfluxBatchModel> data,String measurement);


}
