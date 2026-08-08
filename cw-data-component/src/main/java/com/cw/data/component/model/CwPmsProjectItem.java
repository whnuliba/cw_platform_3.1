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
@CwTable("CW_PMS_PROJECT_ITEM")
public class CwPmsProjectItem  extends ComponentBaseEntity implements Serializable{
    private String id;

    private Date createTime;

    private String createUser;

    private Date lastModifyTime;

    private String lastModifyUser;

    private String permission;

    private Integer status;

    private String projectId;

    private String timeLimit;

    private String taskMode;

    private Date beginTime;

    private Date endTime;

    private String description;

    private String preTask;

    private Integer taskIndex;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private static final long serialVersionUID = 1L;
}