package com.chr.fms.process.entity;

import com.chr.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 
 * 
 */
@Data
public class ProcessFlowDetails extends BaseEntity implements Serializable {

    private String flowId;
    private Integer flowSort;
    private String processId;
    private String templateCode;//对应前端的html名
    private String version;
    private String processCode;
    private String preProcessNode;
    private String nextProcessNode;
    private static final long serialVersionUID = 1L;
}