package com.chr.sso;

import lombok.Data;

import java.io.Serializable;

/**
 * @author xgp
 * @version 1.0
 * @date 2021/7/2 9:28
 * @table
 * @description
 */
@Data
public class SysParameterAndDts implements Serializable {

    private String ParamName;
    private String ParamCode;
    private String ParamKey;
    private String ParamValue;

}
