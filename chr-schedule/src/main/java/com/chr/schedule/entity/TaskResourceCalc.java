package com.chr.schedule.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class TaskResourceCalc extends BaseEntity implements Serializable {

    private String inputData;

    private String outputData;

    private String url;

    private String title;

    private String calcNo;

    private String fieldText;

    private String viewType;

    private static final long serialVersionUID = 1L;
}