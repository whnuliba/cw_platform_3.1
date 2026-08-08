package com.chr.external.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * IAMRequestDto
 * 2023/3/21 8:13
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
@Data
public class IAMRequestDto {
    @JsonProperty("APP_ID")
    private String APP_ID;
    @JsonProperty("SECRET")
    private String SECRET;
    @JsonProperty("apiSecret")
    private String apiSecret;
}
