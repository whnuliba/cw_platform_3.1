package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class HisCapReport extends BaseEntity implements Serializable {

    private String processCode;

    private String processName;

    private String lineNo;

    private String statTime;

    private String grade;

    private Integer cellState;

    private String cellType;

    private Long cellSum;

    private static final long serialVersionUID = 1L;

    public HisCapReport(String id, String processCode, String lineNo, String statTime,Integer cellState, String cellType, Long cellSum) {
        this.setId(id);
        this.processCode = processCode;
        this.lineNo = lineNo;
        this.statTime = statTime;
        this.grade = grade;
        this.cellState = cellState;
        this.cellType = cellType;
        this.cellSum = cellSum;
    }

    public HisCapReport() {
    }
}