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
public class DeviceWearingParts extends BaseEntity implements Serializable {

    private String deviceNo;

    private Integer inventoryQty;

    private String partName;

    private String partCode;

    private Integer useQty;

    private static final long serialVersionUID = 1L;
}