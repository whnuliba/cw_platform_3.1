package com.chr.project.square.fms.entity;

import java.io.Serializable;
import lombok.Data;

/**
 * @author 
 * 
 */
@Data
public class OperationLogWithBLOBs extends OperationLog implements Serializable {
    private String targetMsg;

    private String originalMsg;

    private static final long serialVersionUID = 1L;
}