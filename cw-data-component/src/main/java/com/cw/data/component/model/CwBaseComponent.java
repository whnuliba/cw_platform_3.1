package com.cw.data.component.model;

import java.io.Serializable;
import java.math.BigDecimal;

import com.cw.base.Annotation.CwTable;
import com.cw.base.model.ComponentBaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
@CwTable("CW_BASE_COMPONENT")
public class CwBaseComponent extends ComponentBaseEntity implements Serializable {
    private String pn;

    private String productName;

    private String productDsc;

    private String unit;

    private String unit1;

    private String drawingCode;

    private String pmType;

    private String abcCate;

    private String spPmType;

    private String spec;

    private Integer isKey;

    private Integer isLot;

    private String whNo;

    private String whName;

    private BigDecimal minPack;

    private String packSpec;

    private String pullType;

    private String supplierNo;

    private String lotNo;

    private String seqNo;

    private String distType;

    private String factoryNo;

    private String permission;

    private static final long serialVersionUID = 1L;
}