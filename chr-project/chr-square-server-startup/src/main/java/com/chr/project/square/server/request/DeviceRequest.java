package com.chr.project.square.server.request;

import com.chr.common.Request;
import lombok.Data;

/**
 * @author wanghao
 * @date 2021/6/28 11:25
 * VERSION 1.0
 */
@Data
public class DeviceRequest<T>  extends Request<T> {
    private String resourceNo;
    private String udf1;
    private String udf2;
    private String udf3;
}
