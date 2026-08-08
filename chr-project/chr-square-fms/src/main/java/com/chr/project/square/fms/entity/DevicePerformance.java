package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class DevicePerformance extends BaseEntity implements Serializable {
    private String deviceNo;

    private String deviceId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date stopTime;
    //制程精密度
    @JsonProperty("CP")
    private BigDecimal CP;
    //制程能力指数
    @JsonProperty("CPK")
    private BigDecimal CPK;
    //制程准确度
    @JsonProperty("CA")
    private BigDecimal CA;
    //平均故障间隔时间
    @JsonProperty("MTBF")
    private BigDecimal MTBF;
    //平均故障维修时间
    @JsonProperty("MTTR")
    private BigDecimal MTTR;
    //西格玛
    private BigDecimal sigma;
    //六西格玛
    private BigDecimal sixSigma;
    //控制极限上限
    @JsonProperty("UCL")
    private BigDecimal UCL;
    //控制极限下限
    @JsonProperty("LCL")
    private BigDecimal LCL;
    //规格极限上线
    @JsonProperty("USL")
    private BigDecimal USL;
    //规格极限下限
    @JsonProperty("LSL")
    private BigDecimal LSL;
    //综合设备绩效
    @JsonProperty("OEE")
    private BigDecimal OEE;
    //性能率
    @JsonProperty("OEE1")
    private BigDecimal OEE1;
    //时间利用率
    @JsonProperty("OEE2")
    private BigDecimal OEE2;
    //合格率
    @JsonProperty("OEE3")
    private BigDecimal OEE3;
    //综合厂房绩效
    @JsonProperty("OPE")
    private BigDecimal OPE;
    //厂房性能率
    @JsonProperty("OPE1")
    private BigDecimal OPE1;
    //厂房利用率
    @JsonProperty("OPE2")
    private BigDecimal OPE2;
    //厂房合格率
    @JsonProperty("OPE3")
    private BigDecimal OPE3;
    //厂房编码
    private String plant;
    //线体
    private String lineNo;
    //统计时长
    private Float statisticalTime;

    private static final long serialVersionUID = 1L;
}