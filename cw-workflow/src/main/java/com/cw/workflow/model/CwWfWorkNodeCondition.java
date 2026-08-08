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
public class CwWfWorkNodeCondition extends NativeBaseModel implements Serializable {

    private String nodeId;

    private String nodeOutput;

    private String nextNodeId;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String nextNodeNo;

    private String nodeNo;

    private String wfId;

    private static final long serialVersionUID = 1L;
}