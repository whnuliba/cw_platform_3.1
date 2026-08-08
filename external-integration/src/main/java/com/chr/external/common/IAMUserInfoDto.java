package com.chr.external.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * IAMUserInfoDto
 * 2023/3/21 8:12
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
@Data
public class IAMUserInfoDto {
    @JsonProperty("factory_no")
    private String factory_no;
    @JsonProperty("datetime")
    private String datetime;
    @JsonProperty("requestid")
    private String requestid;
    @JsonProperty("datas")
    private List<IAMUserData> datas;
    @Data
    public static class IAMUserData{
        @JsonProperty("REQUEST")
        private IAMRequestDto REQUEST;
        @JsonProperty("DATA")
        private IAMUserDts DATA;
    }
    @Data
    public static class IAMUserDts{
        @JsonProperty("ACCOUNT_ID")
        private String ACCOUNT_ID;
        @JsonProperty("STATUS")
        private Integer STATUS;
        @JsonProperty("NAME")
        private String NAME;
        @JsonProperty("FIRSTNAME")
        private String FIRSTNAME;
        @JsonProperty("LASTNAME")
        private String LASTNAME;
        @JsonProperty("MOBILE")
        private String MOBILE;
        @JsonProperty("EMAIL")
        private String EMAIL;
        @JsonProperty("EMPL_ID")
        private String EMPL_ID;
        @JsonProperty("BIRTHDAY")
        private String BIRTHDAY;
        @JsonProperty("HIREDATE")
        private String HIREDATE;
        @JsonProperty("DEPT_CODE")
        private String DEPT_CODE;
        @JsonProperty("POST_CODE")
        private String POST_CODE;
        @JsonProperty("POST_NAME")
        private String POST_NAME;
        @JsonProperty("COMPANY")
        private String COMPANY;
        @JsonProperty("USER_TYPE")
        private String USER_TYPE;
        @JsonProperty("LEADER_JOB_NUM")
        private String LEADER_JOB_NUM;
        @JsonProperty("PASSWORD")
        private String PASSWORD;
        @JsonProperty("SEX")
        private Integer SEX;
    }
}
