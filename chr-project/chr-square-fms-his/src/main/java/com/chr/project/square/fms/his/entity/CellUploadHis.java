package com.chr.project.square.fms.his.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.alibaba.fastjson.annotation.JSONField;
import com.chr.project.square.fms.his.base.HisBaseEntity;
import com.chr.project.square.fms.his.base.HisDtsBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CellUploadHis  extends HisBaseEntity implements Serializable {

    private String lotNo;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @JSONField(format= "yyyy-MM-dd HH:mm:ss")
    private Date stopTime;

    private Integer lineState;

    private Integer cellState;

    private String cellBarCode;

    private Integer channel;

    private String cellTypeId;

    private String processId;

    private String stopProcessId;

    private BigDecimal firstInjectWeight;

    private String reason;

    private Integer grade;

    private String errorCode;

    private String remark;

    private BigDecimal k1;

    private BigDecimal k2;

    private BigDecimal k3;

    private BigDecimal ir;

    private BigDecimal ocv1;

    private BigDecimal ocv2;

    private BigDecimal ocv3;

    private BigDecimal ir1;

    private BigDecimal ir2;

    private BigDecimal ir3;

    private BigDecimal dcr1;

    private BigDecimal dcrOcv1;

    private BigDecimal voltage;

    private BigDecimal capacity;

    private BigDecimal secondInjectWeight;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String orderNo;

    private String orderTypeName;

    private String mfgOrderName;

    private String orderId;

    private String lineNo;

    private String lineId;

    private String lineName;

    private String cellType;

    private String cellTypeName;

    private String processCode;

    private String processName;

    private String stopProcessCode;

    private String stopProcessName;

    private String trayNo;

    private String trayId;

    private static final long serialVersionUID = 1L;
}