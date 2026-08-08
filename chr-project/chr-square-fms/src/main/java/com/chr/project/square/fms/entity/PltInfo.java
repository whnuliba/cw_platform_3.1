package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.BaseLongEntity;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class PltInfo  extends BaseLongEntity implements Serializable {

    private String trayNo;

    private String trayType;

    /**w激活ID,历史托盘*/
    @JsonSerialize(using= ToStringSerializer.class)
    private Long actId;
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;
    private Long orderId;
    private String processId;
    private String nextProcessId;
    private Date onTime;
    private Integer	loadState;
    private String	lineNo;
    private String	lotNo;
    private Long ctnId;
    private Integer layer;
    private Long cellTypeId;

    private static final long serialVersionUID = 1L;
}
