package com.cw.base.controller;

import com.chr.base.BaseController;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.eo.SqlInsert;
import com.cw.base.eo.SqlInserts;
import com.cw.base.eo.SqlQuery;
import com.cw.base.service.BaseComponentService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: ComponentBaseController
 * @Date: Create in 10:33 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public abstract class ComponentBaseController<Service extends BaseComponentService,Model> extends BaseController<Service, Model> {
    @PostMapping("createBaseComponent")
    public ResponseEntity createBaseComponent(@RequestBody Request<SqlInsert> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().createBaseComponent(data.getData());
        return ResponseEntity.success();
    }
    @PostMapping("batchCreateBaseComponent")
    public ResponseEntity batchCreateBaseComponent(@RequestBody Request<SqlInserts> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().createBaseComponents(data.getData());
        return ResponseEntity.success();
    }
    @PostMapping("updateById")
    public ResponseEntity updateById(@RequestBody Request<Map<String,Object>> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().updateById(data.getData());
        return ResponseEntity.success();
    }
    @PostMapping("deleteById")
    public ResponseEntity deleteById(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().deleteById(data.getData());
        return ResponseEntity.success();
    }
    @PostMapping("queryPage")
    public ResponseEntity queryPage(@RequestBody Page<SqlQuery> data){
        Result result = service().queryPage(data);
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("query")
    public ResponseEntity query(@RequestBody Request<SqlQuery> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().query(data.getData());
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("delete")
    public ResponseEntity delete(@RequestBody Request<SqlQuery> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().delete(data.getData());
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("update")
    public ResponseEntity update(@RequestBody Request<SqlQuery> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().update(data.getData());
        return ResponseEntity.success(result.getData());
    }
    @PostMapping("queryById")
    public ResponseEntity queryById(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result = service().queryById(data.getData());
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("uploadFile")
    public ResponseEntity uploadFile(@RequestParam(name = "data",required=false)String data,
                                     @RequestParam("file") MultipartFile [] file){
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
        String json = null;
        try {
            Map<String,Object> e = objectMapper.readValue(data,Map.class);
            if(!StringUtil.isNoneEmpty(data))
                throw new BussinessException(ErrorCode.PARAMETER_NULL);
            Result result =  service().fileUpload(e,null,file);
            if(result.isSuccess())
                return ResponseEntity.success(result.getData());
            return ResponseEntity.error(result.getMessage());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
    @PostMapping("deleteFile")
    public ResponseEntity deleteFile(@RequestBody Request<SqlQuery> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result =  service().deleteFile(data.getData().getParameterMap(),null);
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("removeFile")
    public ResponseEntity removeFile(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        Result result =  service().removeFile(data.getData());
        return ResponseEntity.success(result.getData());
    }
    @PostMapping("downloadFile")
    public ResponseEntity downloadFile(@RequestBody Request<String> data, HttpServletResponse response){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        try {
            OutputStream outputStream = response.getOutputStream();
            service().downloadFile(data.getData(),outputStream);
            setHeaders(data.getData(),response);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return ResponseEntity.success();
    }
    private void setHeaders( String fileName, HttpServletResponse response) throws UnsupportedEncodingException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String fn = sdf.format(new Date())+"_"+ fileName;
        // 读取字符编码
        String utf = "UTF-8";
        // 设置响应
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding(utf);
        response.setHeader("Pragma", "public");
        response.setHeader("Cache-Control", "max-age=30");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fn, utf));
    }
}
