package com.chr.schedule.esb;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Class EsbRequest
 * @author: wanghao
 * @Date:2022/9/26 11:07
 * @Version 1.0
 */
@Data
public class EsbRequest implements Serializable {
    private String remoteUrl;
    private String method;//默认POST
    private boolean async;
    private int timeout;
    private boolean original_args; //是否启用接收的参数作为请求的参数转发
    private Object args;
    private List<EsbTask> tasks;
    private Map<String,String> headers;
}
