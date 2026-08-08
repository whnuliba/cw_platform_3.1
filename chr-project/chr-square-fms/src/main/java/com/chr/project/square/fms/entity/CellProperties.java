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
public class CellProperties extends BaseEntity implements Serializable {


    private String cellBarCode;

    private String key;

    private Float value;

    private String unit;

    private static final long serialVersionUID = 1L;
}