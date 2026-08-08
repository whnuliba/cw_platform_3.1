package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * @author
 *
 */
@Data
public class PltInfoView extends BaseEntity implements Serializable {
    @JsonSerialize(using= ToStringSerializer.class)
    private Long trayId;

    private String trayNo;

    private String trayType;

    private String nextProcessId;

    private String processId;

    private String orderId;

    private String processCode;

    private String processName;

    private String nextProcessCode;

    private String nextProcessName;
    @JsonSerialize(using= ToStringSerializer.class)
    private String actId;

    private Integer length;

    private Integer width;

    private Integer cellNumber;
    private Long cellTypeId;

    private static final long serialVersionUID = 1L;
}
