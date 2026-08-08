package com.chr.project.square.wcs.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * VIEW
 */
@Data
public class DailyEfficiencyStatisticsByDayView extends BaseEntity implements Serializable {

    private String day;

    private String lineId;

    private String lineNo;

    private String lineName;

    private Integer okIncrease;

    private Integer NGIncrease;

    private String deviceNo;

    private String processCode;

    private String processName;

    private Integer status;

    private static final long serialVersionUID = 1L;
}