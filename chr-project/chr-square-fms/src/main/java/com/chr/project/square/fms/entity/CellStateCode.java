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
public class CellStateCode extends BaseEntity implements Serializable {

    private Integer stateValue;

    private String stateName;

    private String stateType;

    private static final long serialVersionUID = 1L;
}