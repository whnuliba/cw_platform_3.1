package com.cw.workflow.model;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import com.chr.base.FactoryBaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CwWfDocumentMode extends NativeBaseModel implements Serializable {

    private Integer enableState;

    private String docName;

    private String docNo;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String docRenderScript;

    private String executeScript;

    private String dataScript;

    private String graphScript;

    private String docUri;

    private static final long serialVersionUID = 1L;
}