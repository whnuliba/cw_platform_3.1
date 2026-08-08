package com.chr.external.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * PageDto
 * 2023/3/21 13:47
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Data
public class PageDto {
    @JsonProperty("PAGE_NUM")
    private Integer PAGE_NUM;
    @JsonProperty("PAGE_SIZE")
    private Integer PAGE_SIZE;
}
