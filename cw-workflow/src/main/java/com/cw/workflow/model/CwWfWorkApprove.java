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
public class CwWfWorkApprove extends NativeBaseModel implements Serializable {

    private String approveOpinion;

    private String approveDetails;

    private String docUri;

    private String docId;

    private Date approveTime;

    private String wtState;

    private String approveRole;

    private String jobNo;

    private String deptNo;

    private String currUser;

    private String previousUser;

    private Integer flowState;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String startNodeId;

    private String currNodeId;

    private String rollbackNodeId;

    private String approveType;

    private String nodeParams;

    //PREVIOUS_ID
    private String previousId;

    private String reSubmit;

    private String nextUser;

    private String approveUsername;
    private String approveUserId;
    private String groupName;
    private String groupCode;
    private String jobName;
    private String jobId;
    private String docNo;
    private String docName;
    private String handler;

    private String nextUserName;
    private String nextUserId;
    private CwWfWorkNodeItem nextNode;
    private static final long serialVersionUID = 1L;
}