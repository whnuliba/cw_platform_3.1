package com.chr.webservice.client;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ClassName WebserviceInfo
 * Description
 * Create by 王浩
 * Date 2021/9/16 20:03
 */
public class WebserviceInfo {
    private String targetNamespace;
    private String serverName;
    private String wsdl;
    private LocalDateTime createTime;
    private String methodName;
    private  List<Object> values;

    public List<Object> getValues() {
        return values;
    }

    public void setValues(List<Object> values) {
        this.values = values;
    }

    List<WebserviceParams> params;

    public List<WebserviceParams> getParams() {
        return params;
    }

    public void setParams(List<WebserviceParams> params) {
        this.params = params;
    }

    public String getTargetNamespace() {
        return targetNamespace;
    }

    public void setTargetNamespace(String targetNamespace) {
        this.targetNamespace = targetNamespace;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getWsdl() {
        return wsdl;
    }

    public void setWsdl(String wsdl) {
        this.wsdl = wsdl;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }
}
