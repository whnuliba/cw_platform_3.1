package com.cw.workflow.dto;

import com.cw.workflow.model.CwWfWorkApprove;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * 
 */
@Data
public class CwWfWorkApproveDto extends CwWfWorkApprove implements Serializable {
    private String nodeName;
    private String nodeNo;
    private String approveRole;
    private String nodeType;
    private static final long serialVersionUID = 1L;
}