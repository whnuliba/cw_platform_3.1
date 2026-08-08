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
@CwTable("CW_DYN_TABLE_DATASOURCE")
public class CwDynTableDatasource extends ComponentBaseEntity implements Serializable {

    private String jdbcUri;

    private String jdbcUsername;

    private String jdbcPassword;

    private String jdbcDriver;

    private String dsType;


    private String dsName;

    private Integer status;

    private static final long serialVersionUID = 1L;
}