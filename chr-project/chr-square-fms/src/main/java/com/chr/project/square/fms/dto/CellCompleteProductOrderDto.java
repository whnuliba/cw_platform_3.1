package com.chr.project.square.fms.dto;

import com.chr.base.BaseEntity;
import com.chr.project.square.fms.entity.CellCompleteProductOrder;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author 
 * 
 */
@Data
public class CellCompleteProductOrderDto extends CellCompleteProductOrder {

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date bTime;//上线开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date eTime;//上线结束时间

}