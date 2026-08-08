package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class DataMigrationBarCode implements Serializable {
    private Integer sequence;

    private Date createTime;

    private Date offlineTime;

    private Integer status;

    private String cellBarCode;

    private static final long serialVersionUID = 1L;
}