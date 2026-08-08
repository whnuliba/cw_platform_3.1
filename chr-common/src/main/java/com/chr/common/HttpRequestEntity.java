package com.chr.common;

import java.util.Map;

/**
 * @Author: wanghao
 * @Description: HttpRequestEntity
 * @Date: Create in 10:06 2024/10/17
 * @Modified by: USER
 * @ProjectName: platform-4.0.0
 */
public class HttpRequestEntity {
    private String uri ;
    private String method ;
    private Map<String,String>header ;
    private String content;
    private String contentType;
    private int timeout=6000;
    private boolean enable =false;

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Map<String, String> getHeader() {
        return header;
    }

    public void setHeader(Map<String, String> header) {
        this.header = header;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }
}
