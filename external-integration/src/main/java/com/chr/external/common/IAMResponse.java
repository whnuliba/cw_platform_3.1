package com.chr.external.common;

import lombok.Data;

/**
 * IAMResponse
 * 2023/3/21 8:20
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
@Data
public class IAMResponse<T> {
    private Integer code;
    private String msg;
    private String esRequestid;
    private InnerResult<T> result;
    @Data
    public static class InnerResult<T>{
        private String code;
        private String msg;
        private String esRequestid;
        private T datas;
    }
}
