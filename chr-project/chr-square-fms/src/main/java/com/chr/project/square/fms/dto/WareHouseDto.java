package com.chr.project.square.fms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * ClassName WareHouseDto
 * Description
 * Create by 王浩
 * Date 2021/7/2 9:48
 */
@Data
public class WareHouseDto {
    /**
     * 托盘编码
     */
    private String trayNo;
    /**
     * 记录入时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date inTime;
    /**
     * 记录出时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date outTime;
    /**
     * 时间长度
     */
    private int length;
    /**
     * 工序或状态
     */
    private String processCode;
    /**
     * 出入库标识
     */
    private Integer ioFlag;//进出标识
    /**
     * 货架号
     */
    private String rackCode;
}
