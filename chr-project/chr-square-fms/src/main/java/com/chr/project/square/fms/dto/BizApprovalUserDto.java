package com.chr.project.square.fms.dto;

import lombok.Data;

/**
 * @author wanghao
 * @date 2021/8/26 15:57
 * VERSION 1.0
 */
@Data
public class BizApprovalUserDto {
    private String userId;
    private String bizId;
    private String url;
    private String description;
    private String model;
    private String bizName;
    private String bizCode;
    private Integer currentState;
}
