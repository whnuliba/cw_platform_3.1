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
public class CancelCellFilterInfo extends BaseEntity implements Serializable {

    private String lineNo;

    private String factoryNo;

    private String cellBarCode;

    private String reason;

    private String workType;

    private String processNo;

    private static final long serialVersionUID = 1L;
}