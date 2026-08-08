package com.chr.influx;

import lombok.Data;

import java.util.Map;

/**
 * @Class InfluxBatchModel
 * @author: wanghao
 * @Date:2022/9/29 10:19
 * @Version 1.0
 */
@Data
public class InfluxBatchModel {

    private Map<String, String> tags;
    private Map<String, Object> fields;
}
