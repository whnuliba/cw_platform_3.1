package com.chr.base;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author wanghao
 * @date 2021/6/28 14:24
 * VERSION 1.0
 */
@Data
@AllArgsConstructor
public class BaseTicketDo {
    private String ip;

    private String code;

    private Integer type;

    private String bizCode; //业务代码
}
