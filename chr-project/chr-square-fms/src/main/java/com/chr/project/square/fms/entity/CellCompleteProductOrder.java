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
public class CellCompleteProductOrder  extends BaseEntity implements Serializable {

    private String cellBarCode;

    private String orderNo;

    private String extOrderNo;

    private String sapNo;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date outTime;

    private String trayNo;

    private String rackCode;

    private Integer channel;

    private Long lineId;

    private String lineNo;

    private static final long serialVersionUID = 1L;
}