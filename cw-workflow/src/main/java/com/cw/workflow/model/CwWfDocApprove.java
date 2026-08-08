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
public class CwWfDocApprove  extends NativeBaseModel implements Serializable {
    private String docId;

    private String docNo;

    private String docName;

    private String udf1;

    private String udf2;

    private String udf3;

    private String udf4;

    private String udf5;

    private String udf6;

    private String udf7;

    private String docScript;

    private String approveState;

    private String formId;

    private String tempDocNo;

    private String tempDocUri;

    private String reSubmit;

    private String nextNodeId;

    private String nextWorkId;

    private String nextUser;
    private String nextUserName;
    private String nextUserId;
    private CwWfWorkNodeItem nextNode;
    private static final long serialVersionUID = 1L;
}