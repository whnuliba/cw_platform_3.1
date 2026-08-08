package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class OrderInfo extends BaseLongEntity implements Serializable {

    private String orderNo;

    private String lotNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date stopTime;

    private Integer reportQty;

    private Long cellTypeId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;

    private String mfgOrderName;

    private String factoryName;

    private String orderTypeName;

    private String orderStatusName;

    private String productName;

    private String productRevision;

    private BigDecimal qty;//订单数量

    private String uomName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date plannedStartDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date plannedCompletionDate;

    private String mfgLineName;

    private Boolean isSAPSync;

    private String workCenterName;

    private static final long serialVersionUID = 1L;

}