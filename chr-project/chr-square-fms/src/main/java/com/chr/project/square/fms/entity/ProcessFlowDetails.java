package com.chr.project.square.fms.entity;

import java.io.Serializable;
import java.util.Date;

import com.chr.base.BaseEntity;
import lombok.Data;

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
    private static final long serialVersionUID = 1L;
}