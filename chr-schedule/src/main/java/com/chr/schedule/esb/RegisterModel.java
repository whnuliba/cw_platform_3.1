package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * @Class RegisterModel
 * @author: wanghao
 * @Date:2022/9/26 11:06
 * @Version 1.0
 */
@Data
public class RegisterModel implements Serializable {
    private String ticket;
    private Map<String,Object> prop;
    private EsbReceive receive;
    private EsbRequest request;
    private EsbResponse response;
    private String type;// 注册类型定时任务JOB和ESB
}
