package com.chr.project.square.fms.dto;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * 
 */
@Data
public class HisCapReportDto extends BaseEntity implements Serializable {

    private String processCode;

    private String processName;

    private String lineNo;

    private String statTime;

    private String grade;

    private Integer cellState;

    private String cellType;

    private Integer cellSum;

    private static final long serialVersionUID = 1L;
}