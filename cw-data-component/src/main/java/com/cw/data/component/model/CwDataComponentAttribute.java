package com.cw.data.component.model;

import java.io.Serializable;

import com.cw.base.model.ComponentBaseEntity;
import com.cw.base.Annotation.CwTable;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
@CwTable("CW_DATA_COMPONENT_ATTRIBUTE")
public class CwDataComponentAttribute extends ComponentBaseEntity implements Serializable {

    private String compId;

    private String createModel;

    private String designerUser;

    private String supplierCode;

    private String supplierName;

    private String supplierPhone;

    private Integer updateQty;

    private String designerPart;

    private String permission;

    private String factoryNo;

    private String drawingCode;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private static final long serialVersionUID = 1L;
}