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
@CwTable("CW_PMS_PROJECT_ITEM_USER")
public class CwPmsProjectItemUser  extends ComponentBaseEntity implements Serializable{
    private String id;

    private Date createTime;

    private String createUser;

    private Date lastModifyTime;

    private String lastModifyUser;

    private String permission;

    private Integer status;

    private String itemId;

    private String userId;

    private String userName;

    private String realName;

    private String description;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private static final long serialVersionUID = 1L;
}