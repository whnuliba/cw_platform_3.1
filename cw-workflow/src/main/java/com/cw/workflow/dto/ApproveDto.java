package com.cw.workflow.dto;

import lombok.Data;

@Data
public class ApproveDto {
    private String approveOpinion;
    private String handler; // "NORMAL" ,"COMPLETE"

    public ApproveDto(String approveOpinion, String handler) {
        this.approveOpinion = approveOpinion;
        this.handler = handler;
    }
}
