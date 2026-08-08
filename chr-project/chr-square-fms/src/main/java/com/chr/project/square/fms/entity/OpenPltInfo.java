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
public class OpenPltInfo extends BaseEntity implements Serializable {

    private String trayNos;

    private String orderNo;

    private String lotNo;

    private String lineNo;

    private String cellType;

    private static final long serialVersionUID = 1L;
}