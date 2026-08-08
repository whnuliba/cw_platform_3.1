package com.chr.project.square.task.entity;

import java.io.Serializable;
import lombok.Data;

/**
 * @author 
 * VIEW
 */
@Data
public class HisCapReportView implements Serializable {
    private String statTime;

    private Integer cellState;

    private String cellType;

    private Long lineId;

    private String processCode;

    private Long cellSum;

    private static final long serialVersionUID = 1L;
}