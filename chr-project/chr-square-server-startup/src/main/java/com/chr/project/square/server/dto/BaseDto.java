package com.chr.project.square.server.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author wanghao
 * @date 2021/6/28 10:33
 * VERSION 1.0
 */
@Data
public class BaseDto  implements Serializable {
    private Date inStation;
    private Date outStation;
    private String workShift;
    private String deviceNo;
    private String workPeople;
}
