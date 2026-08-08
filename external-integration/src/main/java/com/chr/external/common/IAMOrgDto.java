package com.chr.external.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * IAMOrgDto
 * 2023/3/21 11:10
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Data
public class IAMOrgDto {
    //组织编码
    @JsonProperty("SN")
    private String SN;
    //组织名称
    @JsonProperty("NAME")
    private String NAME;
    //上级编码
    @JsonProperty("PARENT_SN")
    private String PARENT_SN;
    //排序号
    @JsonProperty("SORT_NUM")
    private Integer SORT_NUM;
    //状态 1启用 2禁用
    @JsonProperty("STATUS")
    private Integer STATUS;
    //简称
    @JsonProperty("SHORT_NAME")
    private String SHORT_NAME;
    //一级组织
    @JsonProperty("PRIMARY_SECTOR")
    private String PRIMARY_SECTOR;
    //组织负责人
    @JsonProperty("DEPT_HEAD")
    private String DEPT_HEAD;
    //所属公司
    @JsonProperty("COMPANY")
    private String COMPANY;
    //地点
    @JsonProperty("LOCATION")
    private String LOCATION;
    //组织级别
    @JsonProperty("DEPT_LVL")
    private String DEPT_LVL;
    //OA分部
    @JsonProperty("OA_BRANCH")
    private String OA_BRANCH;
    //生效日期
    @JsonProperty("EFFECTIVE_DATE")
    private String EFFECTIVE_DATE;
    //失效日期
    @JsonProperty("EXPIRY_DATE")
    private String EXPIRY_DATE;
}
