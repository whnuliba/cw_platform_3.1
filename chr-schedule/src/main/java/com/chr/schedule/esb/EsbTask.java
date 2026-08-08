package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Class EsbTask
 * @author: wanghao
 * @Date:2022/9/26 11:11
 * @Version 1.0
 */
@Data
public class EsbTask implements Serializable {
    //是否落地到日志
    //是否落地的数据库
    //是否到其他日子开口
    private boolean output;//是否作为输出项,默认最后一项
    private String logDir; //DB,LOCAL,REMOTE,INFFLUX1
    private List<DBSql> dbSql;//#{}参数引用
    private String sqlType;//U(UPDATE);Q(QUERY);D(DELETE)
    private Map<String,Object> args;
    private Map<String,Object> tagArgs;//对应influx的索引
    private EsbDataSource ds;
    private boolean batch;
    private String arrArgKey;//批量的参数数组Key
    private int idType; //1 CHAR  2 LONG
    private EsbHttp http;
    private String id;//用于引用，只能是字符串开始
    private Object actuator;//{"redis":{"host":"","port":6379,"poolKey":"","pool":true}}
}
