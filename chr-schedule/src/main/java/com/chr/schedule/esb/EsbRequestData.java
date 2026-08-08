package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;

/**
 * @Class EsbRequestData
 * @author: wanghao
 * @Date:2022/9/26 16:14
 * @Version 1.0
 */
@Data
public class EsbRequestData implements Serializable {
    private String bizCode;
    private Object data;
    private String createTime;
    private String token;
}
