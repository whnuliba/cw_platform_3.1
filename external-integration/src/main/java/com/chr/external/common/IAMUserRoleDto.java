package com.chr.external.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * IAMUserRoleDto
 * 2023/3/21 14:11
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Data
public class IAMUserRoleDto<T> {
    private Integer code;
    private String msg;
    private String esRequestid;
    private IAMUserRoleDto.PageResult<T> result;
    @Data
    public static class PageResult<T>{
        private String code;
        private String msg;
        private String esRequestid;
        @JsonProperty("totalpagesize")
        private Integer totalpagesize;
        @JsonProperty("hasmore")
        private boolean hasmore;
        private T datas;
    }
    @Data
    public static class PageData{
        @JsonProperty("ACCOUNT_ID")
        private String ACCOUNT_ID;
        @JsonProperty("PERM_LIST")
        private List<IAMRoleData>  PERM_LIST;

    }
    @Data
    public static class IAMRoleData{
        @JsonProperty("PERM_ID")
        private String PERM_ID;
        @JsonProperty("PERM_NAME")
        private String PERM_NAME;
        @JsonProperty("PERM_TYPE")
        private String PERM_TYPE;
    }
}
