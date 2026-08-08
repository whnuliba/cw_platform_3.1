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
public class CarryTaskPostDetailHis implements Serializable {
    private String detailId;

    private String groupId;

    private Integer taskSortNum;

    private Integer taskNum;

    private Integer carryType;

    private Integer carryPriority;

    private Boolean isFire;

    private Integer taskState;

    private Integer cmdType;

    private Integer forkNum;

    private Integer fromLocType;

    private String fromLocCtrlCode;

    private Integer toLocType;

    private String toLocCtrlCode;

    private String fork1TaskId;

    private String fork2TaskId;

    private Integer fork1StateBefore;

    private Integer fork2StateBefore;

    private Integer fork1StateAfter;

    private Integer fork2StateAfter;

    private Integer postState;

    private Integer postCount;

    private Integer execState;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date postTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date finishTime;

    private static final long serialVersionUID = 1L;
}