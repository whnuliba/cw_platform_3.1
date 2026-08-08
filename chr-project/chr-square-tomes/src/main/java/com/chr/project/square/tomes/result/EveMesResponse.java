package com.chr.project.square.tomes.result;

import lombok.Data;

/**
 * ClassName EveMesReponse
 * Description
 * Create by 王浩
 * Date 2021/9/23 15:22
 */
@Data
public class EveMesResponse {
    private Integer code;
    private String message;
    private String data;
    private boolean success;
}
