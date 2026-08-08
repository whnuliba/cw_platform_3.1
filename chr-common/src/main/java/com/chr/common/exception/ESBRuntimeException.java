package com.chr.common.exception;

import com.chr.common.ErrorCode;

/**
 * @description: some desc
 * @className EsbRuntimeException
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/3 13:50
 */
public class ESBRuntimeException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    protected int errorCode;
    /**
     * 错误信息
     */
    protected String errorMsg;

    public ESBRuntimeException() {
        super();
    }

    public ESBRuntimeException(ErrorCode error) {
        super(error.message());
        this.errorCode =error.code();
        this.errorMsg = error.message();
    }

    public ESBRuntimeException(ErrorCode error, Throwable cause) {
        super(error.message(), cause);
        this.errorCode = error.code();
        this.errorMsg =  error.message();
    }

    public ESBRuntimeException(String error, Throwable cause) {
        super(error, cause);
        this.errorMsg =  error;
    }

    public ESBRuntimeException(String errorMsg) {
        super(errorMsg);
        this.errorMsg = errorMsg;
    }

    public ESBRuntimeException(int errorCode, String errorMsg) {
        super(errorMsg);
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public ESBRuntimeException(int errorCode, String errorMsg, Throwable cause) {
        super(errorMsg, cause);
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }


    public int getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(int errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public String getMessage() {
        return errorMsg;
    }

    @Override
    public Throwable fillInStackTrace() {
        return this;
    }
}
