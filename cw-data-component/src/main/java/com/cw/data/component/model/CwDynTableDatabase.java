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
@CwTable("CW_DYN_TABLE_DATABASE")
public class CwDynTableDatabase extends ComponentBaseEntity implements Serializable {

    private String databaseName;

    private String databaseComments;

    private String databaseDetails;

    private String dsId;

    private static final long serialVersionUID = 1L;
}