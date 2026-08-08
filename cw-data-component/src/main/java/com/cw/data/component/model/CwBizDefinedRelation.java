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
@CwTable("CW_BIZ_DEFINED_RELATION")
public class CwBizDefinedRelation extends ComponentBaseEntity implements Serializable {


    private String permission;


    private String bizId;

    private String refModel;

    private String relationId;

    private String bizName;

    private String bizCode;

    private String bizComment;

    private String parentColumn;

    private String sonColumn;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String script;

    private static final long serialVersionUID = 1L;
}
