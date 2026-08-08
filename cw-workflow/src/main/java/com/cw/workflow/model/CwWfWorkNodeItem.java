package com.cw.workflow.model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.chr.base.BaseEntity;
import com.chr.base.FactoryBaseEntity;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class CwWfWorkNodeItem extends NativeBaseModel implements Serializable {

    private String nodeType;

    private String nodeState;

    private String approveRole;

    private String deptNo;

    private String jobNo;

    private String approveUser;

    private String nodeNo;

    private String nodeName;

    private String nodeExpress;

    private String wfId;

    private String gatherId;

    private String cronId;

    private String nextNodeId;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String nodeParams;

    /**
     * 是否首节点 开始是Y  非N
     */
    private String start;
    private String previousNodeId;
    private String startNodeId;
    private String approveUsername;
    private String approveUserId;
    private String groupName;
    private String groupCode;
    private String jobName;
    private String jobId;
    private String preNodeNo;
    private String nextNodeNo;
    private List<CwWfWorkNodeCondition> conditions;
    private static final long serialVersionUID = 1L;
}