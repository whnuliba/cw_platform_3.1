package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CellFlowTrack implements Serializable {
    private Long id;

    private Date createTime;

    private Integer status;

    private String processId;

    private Date inStationTime;

    private Date outStationTime;

    private Long extId;

    private static final long serialVersionUID = 1L;
}