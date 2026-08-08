package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @Class EsbHttp
 * @author: wanghao
 * @Date:2022/9/29 15:53
 * @Version 1.0
 */
@Data
public class EsbHttp implements Serializable {
    private String remoteUrl;
    private boolean array;
    private String arrayKey;
    private Object arrayList;
    private String method;
    private boolean async;
    private Map<String,Object> args;
    private int timeout;
    private String id;//在数组的位置，存在指定的值
    private Map<String,String> headers;
}
