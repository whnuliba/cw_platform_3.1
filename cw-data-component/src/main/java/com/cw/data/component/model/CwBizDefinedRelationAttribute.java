package com.cw.data.component.model;

import java.io.Serializable;
import java.util.Date;

import com.cw.base.Annotation.CwTable;
import com.cw.base.model.ComponentBaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
@CwTable("CW_BIZ_DEFINED_RELATION_ATTRIBUTE")
public class CwBizDefinedRelationAttribute extends ComponentBaseEntity implements Serializable {

    private String permission;

    private String relationId;

    private String relationAttr1;

    private String relationAttr2;

    private String relationAttr3;

    private String relationAttr4;

    private String relationAttr5;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String relatiinScript;

    private static final long serialVersionUID = 1L;
}