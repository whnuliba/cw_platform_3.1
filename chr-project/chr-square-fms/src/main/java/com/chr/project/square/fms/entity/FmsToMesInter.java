package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class FmsToMesInter extends BaseEntity implements Serializable {


    private Integer type;

    private String bizName;

    private String bizCode;

    private Integer sendState;

    private String resourceKey;

    private String message;

    private String content;

    private Integer postCount;

    private String postTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间



    private static final long serialVersionUID = 1L;
}