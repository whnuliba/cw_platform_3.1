package com.chr.project.square.fms.dto;

import com.chr.project.square.fms.entity.ProcessFlowDetails;
import lombok.Data;

/**
 * @author wanghao
 * @date 2021/6/23 15:24
 * VERSION 1.0
 */
@Data
public class ProcessDtsDto  extends ProcessFlowDetails {
    private String processCode;
    private String processName;
    private String template;
}
