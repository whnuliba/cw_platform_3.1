package com.chr.fms.process.dto;

import com.chr.fms.process.entity.ProcessFlowDetails;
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
