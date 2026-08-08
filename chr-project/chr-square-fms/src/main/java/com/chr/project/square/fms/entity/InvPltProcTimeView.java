package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * null
 */
@Data
public class InvPltProcTimeView implements Serializable {
    private String pltId;

    private String pltCode;

    private String pltCtrlCode;

    private String pltCateId;

    private String pltCateName;

    private String pltCateCode;

    private Integer capacity;

    private Integer carryState;

    private Integer matlState;

    private Integer reWorkFlag;

    private Integer loadState;

    private Integer mesState;

    private Integer matlCount;

    private Date readyTime;

    private String locId;

    private String locName;

    private String locCode;

    private String laneId;

    private String laneCode;

    private String laneName;

    private String wareId;

    private String wareCode;

    private String wareName;

    private Integer toMatlState;

    private Date finishTime;

    private Date timeOut;

    private String differenceTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间

    private static final long serialVersionUID = 1L;
}