package com.chr.project.square.wcs.entity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * null
 */
@Data
public class CarryTaskInfoHis implements Serializable {
    private String taskId;

    private String taskGroupId;

    private String pltCateId;

    private String pltCateName;

    private String matlCateId;

    private String matlCateName;

    private String pltId;

    private String pltCode;

    private String ctrlCode;

    private Integer taskType;

    private String roadId;

    private String roadName;

    private Integer taskNum;

    private Integer carryType;

    private Boolean isNullPlt;

    private Integer carryPriority;

    private Boolean isFire;

    private Integer taskState;

    private Integer fromLocType;

    private String fromLocId;

    private String fromLocName;

    private String fromCtrlCode;

    private String fromStaGrpName;

    private String fromBoxCode;

    private Integer fromForkNum;

    private Integer fromLanePosition;

    private Integer fromMatlState;

    private Integer fromCodeState;

    private Integer fromMesState;

    private Integer fromCleanState;

    private Integer fromDirState;

    private Integer toLocType;

    private String toLocId;

    private String toLocName;

    private String toCtrlCode;

    private String toStaGrpName;

    private String toBoxCode;

    private Integer toForkNum;

    private Integer toLanePosition;

    private Integer toMatlState;

    private Integer toCodeState;

    private Integer toMesState;

    private Integer toCleanState;

    private Integer toDirState;

    private Integer postState;

    private Integer postCount;

    private Integer execState;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date planExecTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date postTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;

    private String id;

    private static final long serialVersionUID = 1L;
}