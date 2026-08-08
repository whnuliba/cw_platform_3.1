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
 * 氦检工艺
 */
@Data
public class HeCheckProcess extends BaseLongEntity implements Serializable {


    private String lotNo;

    private String cellType;

    private String workNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date inStation;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date outStation;

    private String cellBarCode;
    //腔体真空度
    private Float vacuumRate;
    //抽真空时间
    private Float vacuumTime;
    //腔体信息
    private String cavityInfo;
    //工序名称
    private String processName;
    //回收氦抽真空的压力
    private String vacuumPressure;
    //电芯状态
    private Integer cellState;
    //作业人员
    private String workPeople;
    //设备号
    private String deviceNo;
    //材料BN
    private String bnNo;
    //车间班次
    private String workShift;
    //设备状态
    private Integer deviceState;
    //回HE时间
    private Float backHeTime;
    //注液时间
    private Float liquidTime;
    //回氦后的真空度
    private Float rackHeRate;
    //He气检出值
    private String heCheckVal;
    //腔体压力
    private String cavityPressure;
    //氦检时间
    private Float checkTime;
    //线体Id
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;
    //工序明细ID
    private String processId;
    //流程版本
    private String flowVersion;
    //流程编码
    private String flowCode;
    //温度
    private BigDecimal temp;
    //湿度
    private BigDecimal humidity;
    //空气洁净度
    private BigDecimal airClean;
    //腔体预抽真空报警设定(s)
    private BigDecimal vacuumAlarm;
    //腔体预抽真空实际(Pa)
    private BigDecimal actualVacuum;
    //预抽真空时间设定(s)
    private BigDecimal preVacuumtime;
    //腔体真空报警设定(s)
    private BigDecimal cavityAlarm;
    //腔体真空实际(Pa)
    private BigDecimal actCavityAlarm;
    //腔体抽真空时间设定(s)
    private BigDecimal actVacuumtime;
    //检漏口压力设定(Pa)
    private BigDecimal leakPress;
    //氦检时间设定(s)
    private BigDecimal detectionTime;
    //氦检报警
    private String heAlarm;
    //上传时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date upLoadTime;

    private String remark;

    private String errorCode;

    /**是否复测*/
    private Integer retest;

    private static final long serialVersionUID = 1L;
}