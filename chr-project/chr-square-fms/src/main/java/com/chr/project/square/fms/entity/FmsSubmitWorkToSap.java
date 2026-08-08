package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author
 */
@Data
public class FmsSubmitWorkToSap extends BaseLongEntity implements Serializable {


    //工单  腺体 包公状态 时间范围 电信
    /**
     * 电芯编码
     */
    private String cellBarCode;
    /**
     * 机械工时
     */
    private BigDecimal workHour1;
    /**
     * 人工工时
     */
    private BigDecimal workHour2;
    /**
     * 等待工时
     */
    private BigDecimal workHour3;
    /**
     * 流程编码
     */
    private String processCode;
    /**
     * 线体
     */
    private String lineNo;
    /**
     * 工厂
     */
    private String workSpace;
    /**
     * 工单类型
     */
    private String orderTypeName;
    /**
     * 预留
     */
    private BigDecimal workHour4;
    /**
     * 预留
     */
    private BigDecimal workHour5;

    /**
     * 批次
     */
    private String lotNo;
    /**
     * 提交状态
     */
    private Integer subState;
    /**
     * 行项目
     */
    private Integer rowNo;
    /**
     * 移动类型
     */
    private String moveType;
    /**单位*/
    private String unit;
    /**
     * 单签所在位置
     */
    private String wipSpace;
    /**
     * 货架号
     */
    private String rackCode;
    /**
     * 工单
     */
    private String orderNo;
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date startTime;

    private Integer CellState;
    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date endTime;

    private String message;

    private static final long serialVersionUID = 1L;
}