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
@CwTable("CW_DYN_TABLE_NAME")
public class CwDynTableName extends ComponentBaseEntity implements Serializable {

    private String tableName;

    private String tableComments;

    private String tableMapper;

    private String serviceName;

    private String dataSource;

    private String jdbcUri;

    private String jdbcUsername;

    private String jdbcPassword;

    private String jdbcDriver;

    private String tableIsView;

    private String tableType;

    private String dbId;

    private String bizCode;

    private String ctrlScript;

    private static final long serialVersionUID = 1L;
}
