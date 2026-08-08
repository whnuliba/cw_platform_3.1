package com.chr.external.common;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * IAMResult
 * 2023/3/16 13:59
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
@Data
public class IAMResult {
    @JsonProperty("access_token")
    private String access_token;
    @JsonProperty("token_type")
    private String token_type;
    @JsonProperty("expire_in")
    private Long expire_in;
    @JsonProperty("appId")
    private String appId;
    @JsonProperty("authUrl")
    private String authUrl;
    @JsonProperty("scope")
    private String scope;
    @JsonProperty("error")
    private int error;
    @JsonProperty("error_description")
    private String error_description;
    @JsonProperty("uid")
    private String uid;
    @JsonProperty("logOutUrl")
    private String logOutUrl;
}
