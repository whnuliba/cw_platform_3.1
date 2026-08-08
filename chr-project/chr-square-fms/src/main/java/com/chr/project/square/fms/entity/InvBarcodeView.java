package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * @author 
 * null
 */
@Data
public class InvBarcodeView  implements Serializable {
    private String wareId;

    private String wareCode;

    private String wareName;

    private String laneId;

    private String laneCode;

    private String laneName;

    private String rackId;

    private String rackCode;

    private String rackName;

    private String x;

    private String y;

    private String z;

    private String pltCateId;

    private String pltCateName;

    private String pltCode;

    private String ctrlCode;

    private Integer loadState;

    private Integer matlState;

    private Date readyTime;

    private Integer matlCount;

    private String pltCateCode;

    private String name;

    private Integer value;

    private static final long serialVersionUID = 1L;
}