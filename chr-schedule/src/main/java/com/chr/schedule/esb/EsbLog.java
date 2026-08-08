package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @Class EsbLog
 * @author: wanghao
 * @Date:2022/9/26 12:46
 * @Version 1.0
 */
@Data
public class EsbLog implements Serializable {
    //是否落地到日志
    //是否落地的数据库
    //是否到其他日子开口
    private String logDir; //DB,LOCAL,REMOTE
    private String dbSql;//@{}参数引用
    private Map<String,Object> args;
    private EsbDataSource ds;
}
