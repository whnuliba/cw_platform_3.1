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
@CwTable("CW_DATA_COMPONENT_SUB_ITEM")
public class CwDataComponentSubItem extends ComponentBaseEntity implements Serializable {

    private String itemCode;

    private String itemName;

    private String itemType;

    private String refCode;

    private String refCompId;

    private String refType;

    private String drawingCode;

    private String permission;

    private String itemId;

    private String factoryNo;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private static final long serialVersionUID = 1L;
}