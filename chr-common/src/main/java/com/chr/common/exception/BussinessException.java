package com.chr.common.exception;


import com.chr.common.ErrorCode;

public class BussinessException extends RuntimeException{
    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    protected int errorCode;
    /**
     * 错误信息
     */
    protected String errorMsg;

    public BussinessException() {
        super();
    }

    public BussinessException(ErrorCode error) {
        super(error.message());
        this.errorCode =error.code();
        this.errorMsg = error.message();
    }

    public BussinessException(ErrorCode error, Throwable cause) {
        super(error.message(), cause);
        this.errorCode = error.code();
        this.errorMsg =  error.message();
    }

    public BussinessException(String error, Throwable cause) {
        super(error, cause);
        this.errorMsg =  error;
    }

    public BussinessException(String errorMsg) {
        super(errorMsg);
        this.errorMsg = errorMsg;
    }

    public BussinessException(int errorCode, String errorMsg) {
        super(errorMsg);
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    public BussinessException(int errorCode, String errorMsg, Throwable cause) {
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
