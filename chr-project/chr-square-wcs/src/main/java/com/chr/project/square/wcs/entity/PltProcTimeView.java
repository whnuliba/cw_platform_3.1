package com.chr.project.square.wcs.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * null
 */
@Data
public class PltProcTimeView extends BaseEntity implements Serializable {
    private String pltId;

    private String pltCateId;

    private String pltCateName;

    private Integer capacity;

    private String pltCode;

    private String ctrlCode;

    private Integer carryState;

    private Integer matlState;

    private Integer loadState;

    private Integer codeState;

    private Integer mesState;

    private Integer cleanState;

    private Integer errorState;

    private Date taskTime;

    private Date carryTime;

    private Date readyTime;

    private Date cleanTime;

    private String locName;

    private String locCode;

    private String ctrlCode1;

    private String ctrlCode2;

    private String sourceCode;

    private String laneId;

    private String laneCode;

    private String laneName;

    private String wareId;

    private String wareCode;

    private String wareName;

    private Integer toMatlState;

    private Date finishTime;

    private String differenceTime;

    private static final long serialVersionUID = 1L;
}