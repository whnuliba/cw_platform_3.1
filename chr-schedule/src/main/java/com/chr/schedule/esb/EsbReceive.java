package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Class EsbReceive
 * @author: wanghao
 * @Date:2022/9/26 11:07
 * @Version 1.0
 */
@Data
public class EsbReceive implements Serializable {
    private String protocol;
    private Object data;
    private List<EsbTask> tasks;
    private EsbLog log;
    private Map<String,String> headers;
}
