package com.cw.base.controller;

import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Page;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.file.io.BucketItem;
import com.chr.file.model.MinioQueryDto;
import com.chr.sso.annotation.Anonymous;
import com.cw.base.eo.SqlCondition;
import com.cw.base.eo.SqlInsert;
import com.cw.base.eo.SqlInserts;
import com.cw.base.eo.SqlQuery;
import com.cw.base.model.ComponentBaseEntity;
import com.cw.base.service.BaseComponentService;
import com.cw.base.service.MyCommonBaseComponentService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: MyCommonBaseController
 * @Date: Create in 16:10 2024/1/4
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("cw/dyn")
public class MyCommonBaseController extends ComponentBaseController<MyCommonBaseComponentService, ComponentBaseEntity> {
    @Autowired
    private MyCommonBaseComponentService myCommonBaseComponentService;
    @Override
    protected MyCommonBaseComponentService service() {
        return myCommonBaseComponentService;
    }
    @PostMapping("createBaseComponent/{tableName}")
    public ResponseEntity createBaseComponentDyn(@PathVariable("tableName") String tableName,@RequestBody Request<SqlInsert> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(tableName))
            throw new BussinessException("业务参数URLKey不能为空");
        if(!StringUtil.isNoneEmpty(data.getData().getTableName()))
            data.getData().setTableName(tableName);
        Result result = service().createBaseComponent(data.getData());
        return ResponseEntity.success();
    }
    @PostMapping("batchCreateBaseComponent/{tableName}")
    public ResponseEntity batchCreateBaseComponentDyn(@PathVariable("tableName") String tableName,@RequestBody Request<SqlInserts> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(data.getData().getTableName()))
            data.getData().setTableName(tableName);
        Result result = service().createBaseComponents(data.getData());
        return ResponseEntity.success();
    }
    @PostMapping("updateById/{tableName}")
    public ResponseEntity updateByIdDyn(@PathVariable("tableName") String tableName,@RequestBody Request<Map<String,Object>> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.setTableName(tableName);
        sqlQuery.addWhere("ID",SqlCondition.EQ,data.getData());
        Result result = service().update(sqlQuery);
        return ResponseEntity.success();
    }
    @PostMapping("deleteById/{tableName}")
    public ResponseEntity deleteByIdDyn(@PathVariable("tableName") String tableName,  @RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.setTableName(tableName);
        sqlQuery.addWhere("ID",SqlCondition.EQ,data.getData());
        Result result = service().delete(sqlQuery);
        return ResponseEntity.success();
    }
    @Anonymous
    @PostMapping("queryPage/{tableName}")
    public ResponseEntity queryPageDyn(@PathVariable("tableName") String tableName,@RequestBody Page<SqlQuery> data){
        Result result = service().queryPage(data);
        if(data.getRequestData() ==null)
        {
            SqlQuery sqlQuery = new SqlQuery();
            sqlQuery.setTableName(tableName);
            data.setRequestData(sqlQuery);
        }
        if(!StringUtil.isNoneEmpty(data.getRequestData().getTableName()))
            data.getRequestData().setTableName(tableName);
        return ResponseEntity.success(result.getData());
    }
    @Anonymous
    @PostMapping("query/{tableName}")
    public ResponseEntity queryDyn(@PathVariable("tableName") String tableName,@RequestBody Request<SqlQuery> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(data.getData().getTableName()))
            data.getData().setTableName(tableName);
        Result result = service().query(data.getData());
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("delete/{tableName}")
    public ResponseEntity delete(@PathVariable("tableName") String tableName,@RequestBody Request<SqlQuery> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(data.getData().getTableName()))
            data.getData().setTableName(tableName);
        Result result = service().delete(data.getData());
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("update/{tableName}")
    public ResponseEntity update(@PathVariable("tableName") String tableName,@RequestBody Request<SqlQuery> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        if(!StringUtil.isNoneEmpty(data.getData().getTableName()))
            data.getData().setTableName(tableName);
        Result result = service().update(data.getData());
        return ResponseEntity.success(result.getData());
    }
    @Anonymous
    @PostMapping("queryById/{tableName}")
    public ResponseEntity queryById(@PathVariable("tableName") String tableName,@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        SqlQuery sqlQuery = new SqlQuery();
        sqlQuery.setTableName(tableName);
        sqlQuery.addWhere("ID", SqlCondition.EQ,data.getData());
        Result result = service().query(sqlQuery);
        return ResponseEntity.success(result.getData());
    }
    @PostMapping("query/{mode}/{key}")
    public ResponseEntity extendQuery(@PathVariable("mode") String mode,@PathVariable("key") String key,@RequestBody Map<String,Object> data){
        Result result = service().extendQuery(mode,key,data);
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("update/{mode}/{key}")
    public ResponseEntity extendUpdate(@PathVariable("mode") String mode,@PathVariable("key") String key,@RequestBody Map<String,Object> data){
        Result result = service().extendUpdate(mode,key,data);
        return ResponseEntity.success(result.getData());
    }

    @Anonymous
    @PostMapping("guest/query/{mode}/{key}")
    public ResponseEntity extendGuestQuery(@PathVariable("mode") String mode,@PathVariable("key") String key,@RequestBody Map<String,Object> data){
        Result result = service().extendQuery(mode,key,data);
        return ResponseEntity.success(result.getData());
    }
    @Anonymous

    @PostMapping("guest/update/{mode}/{key}")
    public ResponseEntity extendGuestUpdate(@PathVariable("mode") String mode,@PathVariable("key") String key,@RequestBody Map<String,Object> data){
        Result result = service().extendUpdate(mode,key,data);
        return ResponseEntity.success(result.getData());
    }

    @PostMapping("uploadFile")
    public ResponseEntity uploadFile(@RequestParam(name = "data",required=false)String data,
                                     @RequestParam("file") MultipartFile[] file){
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
    @Anonymous
    @PostMapping("queryFiles")
    private ResponseEntity queryMinioFiles(@RequestBody Request<MinioQueryDto> data){
        if(!Request.isRequest(data))
            throw new BussinessException("上传参数不能为空");
        Result<List<BucketItem>> result = service().minIOObjects(data.getData().getBucket()
                ,data.getData().getPrefix()
                ,data.getData().isRecursive()
                ,data.getData().getExtraHeaders()
                ,data.getData().getExtraQueryParams()
        );
        return ResponseEntity.success(result.getData());
    }
    @Anonymous
    @PostMapping("queryMainFolder")
    private ResponseEntity queryMainFolder(){
        Result<List<String>> result = service().minIOBuckets();
        return ResponseEntity.success(result.getData());
    }
    @Anonymous
    @PostMapping("createFile")
    public ResponseEntity createFile(@RequestParam(name = "bucketName",required=false)String  bucketName,
                                     @RequestParam(name = "folder",required=false)String  folder,
                                     @RequestParam("file") MultipartFile[] file){
        service().createFile(bucketName,folder,file);
        return ResponseEntity.success();
    }
    @Anonymous
    @PostMapping("delFile")
    public ResponseEntity delFile(@RequestBody Request<OperationFileInfo> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        service().removeFile(data.getData().bucketName,data.getData().folder,data.getData().fileName);
        return ResponseEntity.success();
    }
    @Anonymous
    @PostMapping("pullFile")
    public ResponseEntity pullFile(@RequestBody Request<OperationFileInfo> data,HttpServletResponse response){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        try {
            OutputStream outputStream = response.getOutputStream();
            service().pullFile(data.getData().bucketName,data.getData().folder,data.getData().fileName,outputStream);
            setHeaders(data.getData().fileName,response);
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
    public static class OperationFileInfo{
        private String  bucketName;
        private String  folder;
        private String fileName;

        public String getBucketName() {
            return bucketName;
        }

        public void setBucketName(String bucketName) {
            this.bucketName = bucketName;
        }

        public String getFolder() {
            return folder;
        }

        public void setFolder(String folder) {
            this.folder = folder;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }
    }
}
