package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class CellUploadView  extends BaseLongEntity implements Serializable {

    private String lotNo;

    private Date startTime;

    private Date stopTime;

    private Integer lineState;

    private Integer cellState;

    private String orderNo;

    private String lineNo;

    private String lineName;

    private String cellType;

    private String cellTypeName;

    private String processCode;

    private String processName;

    private String stopProcessCode;

    private String stopProcessName;

    private String cellBarCode;

    private String trayNo;

    private Integer channel;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;
    @JsonSerialize(using= ToStringSerializer.class)
    private String orderId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long cellTypeId;
    /**工序ID*/
    private String processId;

    private String stopProcessId;

    private BigDecimal firstInjectWeight;//一次注液的重量

    private String reason;//备注或拦截原因

    private Integer grade;

    private String mfgOrderName;

    private String orderTypeName;

    private String errorCode;

    private String remark;


    private BigDecimal k1;

    private BigDecimal k2;

    private BigDecimal k3;

    private BigDecimal k4;

    private BigDecimal k5;

    private BigDecimal k6;

    private BigDecimal k7;

    private BigDecimal k8;


    private BigDecimal ir;

    private BigDecimal ocv1;

    private BigDecimal ocv2;

    private BigDecimal ocv3;


    private BigDecimal ocv4;

    private BigDecimal ocv5;

    private BigDecimal ocv6;

    private BigDecimal ocv7;

    private BigDecimal ocv8;

    private BigDecimal ir1;

    private BigDecimal ir2;

    private BigDecimal ir3;


    private BigDecimal ir4;

    private BigDecimal ir5;

    private BigDecimal ir6;

    private BigDecimal ir7;

    private BigDecimal ir8;


    private BigDecimal dcr1;

    private BigDecimal dcrOcv1;

    private BigDecimal voltage;

    private BigDecimal capacity;

    private BigDecimal secondInjectWeight;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private BigDecimal voltage1;

    private BigDecimal capacity1;

    private BigDecimal voltage3;

    private BigDecimal capacity3;

    private static final long serialVersionUID = 1L;
}
