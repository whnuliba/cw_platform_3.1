package com.cw.data.component.model;

import java.io.Serializable;
import java.util.Date;

import com.cw.base.model.ComponentBaseEntity;
import com.cw.base.Annotation.CwTable;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
@CwTable("CW_DYN_TABLE_COLUMN")
public class CwDynTableColumn extends ComponentBaseEntity implements Serializable {
    private String id;

    private String columnName;

    private String columnComments;

    private String columnMapper;

    private String columnType;

    private Integer columnLength;

    private String columnIsNull;

    private String columnDefault;

    private String columnJdbcType;

    private String columnState;

    private Integer status;

    private String createUser;

    private Date createTime;

    private String columnCodeType;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String udf8;

    private String udf9;

    private String udf10;

    private String tableId;

    private static final long serialVersionUID = 1L;
}