package com.chr.project.square.fms.pojo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Class UploadCellPo
 * @author: wanghao
 * @Date:2022/3/14 13:01
 * @Version 1.0
 */
@Data
public class UploadCellPo {
    private Long id;
    private Date createTime;
    private String CreateUser;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long orderId;

    private String lotNo;

    @JsonSerialize(using= ToStringSerializer.class)
    private Long cellTypeId;

    private String cellBarCode;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long lineId;

    private String processId;

    private Integer lineState;

    private Date startTime;

    private Integer cellState;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;

    private Integer channel;


    private String reason;//备注或拦截原因

    private Integer grade;

    private String errorCode;

    private String remark;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private Long actId;

}
