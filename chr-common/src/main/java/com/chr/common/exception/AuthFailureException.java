package com.chr.common.exception;

import com.chr.common.ErrorCode;

/**
 * @author wanghao
 * @date 2021/6/18 10:19
 * VERSION 1.0
 */
public class AuthFailureException extends BussinessException {
    public AuthFailureException(String errorMsg) {
        super(errorMsg);
    }
    public AuthFailureException(String error, Throwable cause) {
        super(error, cause);
    }
}
