package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Class EsbResponse
 * @author: wanghao
 * @Date:2022/9/26 11:07
 * @Version 1.0
 */
@Data
public class EsbResponse implements Serializable {
    private String receiveKey;
    private Object  result; //{code:200,message:ref:ref:ref,data:ref:ref:ref}
    private Object errorResult;
    private boolean el;
    private EsbEl expr;
    private List<EsbTask> tasks;
}
