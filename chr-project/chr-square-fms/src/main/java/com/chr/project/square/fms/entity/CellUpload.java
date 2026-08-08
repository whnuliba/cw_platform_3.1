package com.chr.project.square.fms.entity;

import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author
 *
 */
@Data
public class CellUpload extends BaseLongEntity implements Serializable {
    @JsonSerialize(using= ToStringSerializer.class)
    private Long orderId;

    private String lotNo;

    private Date startTime;

    private Date stopTime;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long cellTypeId;

    private String cellBarCode;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;

    private String stopProcessId;

    private String processId;

    private Integer lineState;

    private Integer cellState;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;

    private Integer channel;

    private BigDecimal firstInjectWeight;//一次注液的重量

    private String reason;//备注或拦截原因

    private Integer grade;

    private String errorCode;

    private String remark;

    private BigDecimal k1;

    private BigDecimal k2;

    private BigDecimal k3;

    private BigDecimal ocv1;

    private BigDecimal ocv2;

    private BigDecimal ocv3;

    private BigDecimal ir1;

    private BigDecimal ir2;

    private BigDecimal ir3;

    private BigDecimal dcr1;

    private BigDecimal dcrOcv1;

    private BigDecimal ir;

    private BigDecimal voltage;

    private BigDecimal capacity;

    private BigDecimal secondInjectWeight;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private Long actId;

    private static final long serialVersionUID = 1L;
}
