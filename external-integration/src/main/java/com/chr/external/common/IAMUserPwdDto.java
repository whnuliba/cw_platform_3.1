package com.chr.external.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * IAMUserPwdDto
 * 2023/3/21 10:36
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Data
public class IAMUserPwdDto {
    @JsonProperty("PASSWORD")
    private String PASSWORD;
    @JsonProperty("ACCOUNT_ID")
    private String ACCOUNT_ID;
}
