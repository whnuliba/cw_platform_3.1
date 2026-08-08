package com.chr.project.square.fms.dto;

import lombok.Data;

import java.util.List;

/**
 * 根据多工序查询
 */
@Data
public class RequestMultiProcessReturnDto {
    private String cellType;
    private Integer state;//状态，是否复测、还是正常等
    private List<String> processCodes;//工序

}
