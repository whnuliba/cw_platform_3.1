package com.chr.common.exception;

/**
 * @description: some desc
 * @className EsbBussinessException
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/10/2 20:50
 */
public class ESBException extends Exception {
    private String esbMessage;
    private String errorCode;
    public ESBException(String esbMessage,String errorCode){
        super(esbMessage);
        this.errorCode=errorCode;
        this.esbMessage=esbMessage;
    }
    public ESBException(String esbMessage){
        super(esbMessage);
        this.errorCode="ERROR";
        this.esbMessage=esbMessage;
    }

    public String getEsbMessage() {
        return esbMessage;
    }

    public void setEsbMessage(String esbMessage) {
        this.esbMessage = esbMessage;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}
