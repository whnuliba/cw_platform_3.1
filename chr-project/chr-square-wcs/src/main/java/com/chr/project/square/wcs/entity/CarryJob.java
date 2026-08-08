package com.chr.project.square.wcs.entity;

import lombok.Data;

/**
 * @ProjectName chr-platform
 * @Package com.chr.project.square.wcs.entity
 * @ClassName CarryJob
 * @Author "XGP"
 * @Description
 * @Date 2021/09/09 1411
 * @Version 1.0
 */
@Data
public class CarryJob {
    private Integer sortNum;
    private String jobGroup;
    private String jobCode;
    private Integer ctrlTag;
    private Integer useState;
}
