package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CellFlowMapping implements Serializable {
    private String cellBarCode;
    private Long id;

    private Long extId;

    private Long cellId;

    private Date createTime;

    private Long trayId;

    private static final long serialVersionUID = 1L;
}