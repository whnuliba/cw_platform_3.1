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
public class IAMPageRequestDto<T> {
    @JsonProperty("factory_no")
    private String factory_no;
    @JsonProperty("datetime")
    private String datetime;
    @JsonProperty("requestid")
    private String requestid;
    private IAMData<T> datas;

    @Data
    public static class IAMData<T>{
        @JsonProperty("REQUEST")
        private IAMRequestDto REQUEST;
        @JsonProperty("DATA")
        private T DATA;
    }



}
