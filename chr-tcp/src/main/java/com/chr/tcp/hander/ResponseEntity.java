package com.chr.tcp.hander;

import com.alibaba.fastjson.JSON;
import com.chr.common.result.Result;

import java.nio.charset.Charset;

/**
 * @Class ResponseEntity
 * @author: wanghao
 * @Date:2021/12/30 17:00
 * @Version 1.0
 */
public class ResponseEntity {
    private Object data;
    private Charset charset;

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Charset getCharset() {
        return charset;
    }

    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    public ResponseEntity(Object data, Charset charset) {
        this.data = data;
        if(data instanceof Result){
            this.data = data==null?"": JSON.toJSONString(data);
        }else if(data instanceof String)
            this.data = data.toString();
        else if(data instanceof Number)
            this.data =data;
        if(charset==null)
            charset = Charset.defaultCharset();
        this.charset = charset;
    }


    public ResponseEntity() {
    }
}
