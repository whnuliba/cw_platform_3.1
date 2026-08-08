package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 激光焊接
 */
@Data
public class LaserWeld extends BaseLongEntity implements Serializable {
    private String lotNo;

    private String cellType;

    private String workNo;

    private String workShift;

    private Integer deviceState;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date outStation;

    private String cellBarCode;

    private String workPeople;

    private String deviceNo;

    private Integer cellState;

    private String processName;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;
    //激光清洁速度
    private BigDecimal lcSpeed;
    //激光清洗功率
    private BigDecimal lcFrequency;
    //清洗次数
    private Integer washTime;
    //激光峰值功率
    private BigDecimal peakPower;
    //激光预焊频率
    private BigDecimal frequency;
    //激光预焊速度
    private BigDecimal weldSpeed;
    //激光预焊离焦量离焦量
    private BigDecimal defocus;
    //激光预焊脉宽
    private BigDecimal pulseWidth;
    //上钉偏移量
    private BigDecimal offsetTop;
    //焊接偏移量
    private BigDecimal weldOffset;
    //激光预焊保护气流量1
    private BigDecimal protFlow;
    //拉爆耐压强度
    private BigDecimal tecStrength;
    //最大熔深
    private BigDecimal maxPenetration;
    //最大熔宽
    private BigDecimal maxWidth;
    //有效熔深
    private BigDecimal effectivePenetration;
    //焊接工位
    private String weldStation;
    //材料 B/N（密封钉，密封胶粒）
    private String bnNo;
    //参数判定结果
    private String result;
    //焊后检查结果（出入站时间）
    private String weldCheck;
    //流程版本
    private String flowVersion;
    //流程编码
    private String flowCode;
    //激光清洗Z轴距离
    private BigDecimal laserZAway;
    //激光清洗离焦量
    private BigDecimal laserDefocus;
    //激光预焊功率
    private BigDecimal laserPower;
    //保护气压
    private BigDecimal protectPress;
    //激光满焊功率
    private BigDecimal laserFullPower;
    //激光满焊速度
    private BigDecimal laserFullSpeed;
    //激光满焊脉宽
    private BigDecimal laserFullPulseWidth;
    //激光预焊离焦量
    private BigDecimal laserDefocusAmount;
    //激光预焊保护气流量
    private BigDecimal laserProtFlow;
    //除尘风速
    private BigDecimal dustWindSpeed;

    private String remark;

    private String topCover;
    private String jigName;
    private String cleanCcdResult;
    private String nailResult;
    private String weldCcdResult;

    private String errorCode;

    /**是否复测*/
    private Integer retest;
    private static final long serialVersionUID = 1L;
}