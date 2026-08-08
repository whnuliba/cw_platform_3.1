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
public class CellDetails extends BaseEntity implements Serializable {


    private String trayNo;

    private String cellType;

    private Integer cellState;

    private String pltId;

    private String processId;

    private String locNo;

    private Date inStationTime;

    private Float sigma;

    private Float capacity;

    private Float energy;

    private Float OCV1;

    private Float IR1;

    private Float OCV2;

    private Float IR2;

    private Float k1;

    private Float DV;

    private static final long serialVersionUID = 1L;
}