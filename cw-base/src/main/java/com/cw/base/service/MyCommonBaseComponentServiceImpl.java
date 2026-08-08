package com.cw.base.service;

import com.chr.common.ApplicationContextUtils;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.common.utils.MapUtils;
import com.chr.file.FileHandler;
import com.chr.file.FileInfo;
import com.cw.base.eo.SqlCondition;
import com.cw.base.eo.SqlQuery;
import com.cw.base.mapper.MyCommonBaseMapper;
import com.cw.base.model.ComponentBaseEntity;
import com.cw.base.model.HandleFileDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: MyCommonBaseComponentServiceImpl
 * @Date: Create in 16:02 2024/1/4
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@Service
public class MyCommonBaseComponentServiceImpl extends BaseComponentServiceImpl<MyCommonBaseMapper, ComponentBaseEntity> implements MyCommonBaseComponentService{

    @Autowired
    private MyCommonBaseMapper mapper;
    @Override
    protected MyCommonBaseMapper mapper() {
        return mapper;
    }

    @Override
    protected ComponentBaseEntity defaultModel() {
        return new ComponentBaseEntity();
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result fileUpload(Map<String,Object> map,ComponentBaseEntity model, MultipartFile[] files) {
        if(map==null)
            throw new BussinessException("数据参数不能为空");
        //处理3个必要字段 ROW_RECORD/FIELD
        String filename = "";
        String folder_1 = "";
        if(!MapUtils.hasValueByStringKey(map,"ROW_RECORD"))
            throw new BussinessException("默认方法下必须存在指定行记录标识，也可以是ID");
        if(!MapUtils.hasValueByStringKey(map,"FIELD"))
            throw new BussinessException("默认方法下必须存在指定属性标识，也可以是字段名称");
        if(!MapUtils.hasValueByStringKey(map,"ROW_INDEX_ONLY"))
            throw new BussinessException("默认方法下必须存在指定行唯一标识，用于找到唯一记录，也可以是字段名称ID");
        String ROW_RECORD = map.get("ROW_RECORD").toString(); //默认是ID
        String FIELD = map.get("FIELD").toString();//主要用与存放文件名 一般是自字段
        String ROW_INDEX_ONLY = map.get("ROW_INDEX_ONLY").toString();
        if(map.containsKey("ROW_RECORD"))
            map.remove("ROW_RECORD");
        if(map.containsKey("FIELD"))
            map.remove("FIELD");
        if(map.containsKey("ROW_INDEX_ONLY"))
            map.remove("ROW_INDEX_ONLY");
        if(!MapUtils.hasValueByStringKey(map,ROW_INDEX_ONLY))
            throw new BussinessException("唯一标识没有指定的值，无法锁定行对象，请检查");

        if(map.containsKey(FIELD) && map.get(FIELD)!=null)
        {
            filename=map.get(FIELD).toString();
        }
        if(MapUtils.hasValueByStringKey(map,ROW_RECORD))
        {
            folder_1=map.get(ROW_RECORD).toString();
        }
        String path = (StringUtil.isNoneEmpty(folder_1)?folder_1+"/"+FIELD:FIELD)+"/";
        try {
            List<String> fns =  new ArrayList<>();//String[files.length];
            SqlQuery sqlQuery = SqlQuery.createQuery().addWhere(ROW_INDEX_ONLY, SqlCondition.EQ,map.get(ROW_INDEX_ONLY));
            List<Map<String,Object>> mapList = (List<Map<String, Object>>) query(sqlQuery).getData();
            if(mapList==null || mapList.size()==0)
                throw new BussinessException("当前供应商项目已经不存在");
            for (MultipartFile file:files){
                fns.add(file.getOriginalFilename());
            }
            List<String> exists = new ArrayList<>();
            if(StringUtil.isNoneEmpty(filename)){
                exists.addAll(Arrays.asList(filename.split(";")));
            }
            for (String fn :fns ){
                if(exists.contains(fn))
                    continue;
                exists.add(fn);
            }
            String aliasName = String.join(";",exists);
            Map<String,Object> objectMap = mapList.get(0);
            objectMap.put(FIELD,aliasName);
            updateById(objectMap);

            FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
            for (MultipartFile file:files){
                FileInfo fileInfo = new FileInfo();
                fileInfo.setContentType(file.getContentType());
                String fullPath = tableComments()+"/"+path+file.getOriginalFilename();
                String newfullPath = tableComments()+"/"+path+"his/"+file.getOriginalFilename();
                fileHandler.minIORename(null,newfullPath,fullPath);
                fileInfo.setFileName(fullPath);
                fileInfo.setFileSize(file.getSize());
                fns.add(file.getOriginalFilename());
                fileHandler.minIOUpload(fileInfo,file.getInputStream());
            }

        }  catch (IOException e) {
            throw new RuntimeException(e);
        }

        return Result.ok();
    }
    @Override
    public Result removeFile(String data) {
        HandleFileDto<ComponentBaseEntity> handleFileDto = new HandleFileDto<>();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String,Object> mapObj = objectMapper.readValue(data,Map.class);
            if(!MapUtils.hasValueByStringKey(mapObj,"fileName")){
                throw new BussinessException("fileName不存在");
            }
            handleFileDto.setFileName(mapObj.get("fileName").toString());
            if(!MapUtils.hasValueByStringKey(mapObj,"details")){
                throw new BussinessException("details不存在");
            }


            Map<String,Object> map = (Map<String, Object>) mapObj.get("details");
            String filename = "";
            String folder_1 = "";
            if(!MapUtils.hasValueByStringKey(map,"ROW_RECORD"))
                throw new BussinessException("默认方法下必须存在指定行记录标识，也可以是ID");
            if(!MapUtils.hasValueByStringKey(map,"FIELD"))
                throw new BussinessException("默认方法下必须存在指定属性标识，也可以是字段名称");
//            if(!MapUtils.hasValueByStringKey(map,"ROW_INDEX_ONLY"))
//                throw new BussinessException("默认方法下必须存在指定行唯一标识，用于找到唯一记录，也可以是字段名称ID");
            String ROW_RECORD = map.get("ROW_RECORD").toString(); //默认是ID
            String FIELD = map.get("FIELD").toString();//主要用与存放文件名 一般是自字段
            String ROW_INDEX_ONLY = map.get("ROW_INDEX_ONLY").toString();
            if(map.containsKey("ROW_RECORD"))
                map.remove("ROW_RECORD");
            if(map.containsKey("FIELD"))
                map.remove("FIELD");
            if(map.containsKey("ROW_INDEX_ONLY"))
                map.remove("ROW_INDEX_ONLY");
            if(!MapUtils.hasValueByStringKey(map,ROW_INDEX_ONLY))
                throw new BussinessException("唯一标识没有指定的值，无法锁定行对象，请检查");

            if(map.containsKey(FIELD) && map.get(FIELD)!=null)
            {
                filename=map.get(FIELD).toString();
            }
            if(MapUtils.hasValueByStringKey(map,ROW_RECORD))
            {
                folder_1=map.get(ROW_RECORD).toString();
            }
            List<String> fileNames = new ArrayList<>();
            //删除文件字段
            if(StringUtil.isNoneEmpty(filename)){
                for(String f : filename.split(";")){
                    if(!f.equals(handleFileDto.getFileName())){
                        fileNames.add(f);
                    }
                }
            }
            if(fileNames.size()>0)
                map.put(FIELD,String.join(";",fileNames));
            else
                map.put(FIELD,"");
            updateById(map);
            String path = (StringUtil.isNoneEmpty(folder_1)?folder_1+"/"+FIELD:FIELD)+"/"+handleFileDto.getFileName();
            FileInfo fileInfo = new FileInfo();
            String fullPath = tableComments()+"/"+path;
            fileInfo.setFileName(fullPath);
            FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
            fileHandler.minIORemoveFile(fileInfo);
            return Result.ok();
        }catch (Exception ex){
            throw new BussinessException(ex.getMessage());
        }
    }

    @Override
    public Result<InputStream> downloadFile(String data, OutputStream outputStream) {
        HandleFileDto<ComponentBaseEntity> handleFileDto = new HandleFileDto<>();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String,Object> mapObj = objectMapper.readValue(data,Map.class);
            if(!MapUtils.hasValueByStringKey(mapObj,"fileName")){
                throw new BussinessException("fileName不存在");
            }
            handleFileDto.setFileName(mapObj.get("fileName").toString());
            if(!MapUtils.hasValueByStringKey(mapObj,"details")){
                throw new BussinessException("details不存在");
            }


            Map<String,Object> map = (Map<String, Object>) mapObj.get("details");
            String filename = "";
            String folder_1 = "";
            if(!MapUtils.hasValueByStringKey(map,"ROW_RECORD"))
                throw new BussinessException("默认方法下必须存在指定行记录标识，也可以是ID");
            if(!MapUtils.hasValueByStringKey(map,"FIELD"))
                throw new BussinessException("默认方法下必须存在指定属性标识，也可以是字段名称");
            if(!MapUtils.hasValueByStringKey(map,"ROW_INDEX_ONLY"))
                throw new BussinessException("默认方法下必须存在指定行唯一标识，用于找到唯一记录，也可以是字段名称ID");
            String ROW_RECORD = map.get("ROW_RECORD").toString(); //默认是ID
            String FIELD = map.get("FIELD").toString();//主要用与存放文件名 一般是自字段
            String ROW_INDEX_ONLY = map.get("ROW_INDEX_ONLY").toString();
            if(map.containsKey("ROW_RECORD"))
                map.remove("ROW_RECORD");
            if(map.containsKey("FIELD"))
                map.remove("FIELD");
            if(map.containsKey("ROW_INDEX_ONLY"))
                map.remove("ROW_INDEX_ONLY");
            if(!MapUtils.hasValueByStringKey(map,ROW_INDEX_ONLY))
                throw new BussinessException("唯一标识没有指定的值，无法锁定行对象，请检查");

            if(map.containsKey(FIELD) && map.get(FIELD)!=null)
            {
                filename=map.get(FIELD).toString();
            }
            if(MapUtils.hasValueByStringKey(map,ROW_RECORD))
            {
                folder_1=map.get(ROW_RECORD).toString();
            }
            String path = (StringUtil.isNoneEmpty(folder_1)?folder_1+"/"+FIELD:FIELD)+"/"+handleFileDto.getFileName();
            FileInfo fileInfo = new FileInfo();
            String fullPath = tableComments()+"/"+path;
            fileInfo.setFileName(fullPath);
            FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
            Result<InputStream> result = fileHandler.minIODownload(fileInfo);
            InputStream inputStream = result.getData();
            try {
                byte[] bytes = new byte[1024];
                int len = 0;
                while ((len=inputStream.read(bytes))>0) {
                    outputStream.write(bytes,0,len);
                }
                outputStream.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }finally {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

        } catch (JsonProcessingException e) {
            throw new BussinessException(e.getMessage());
        }
        return Result.ok();
    }

    @Override
    public Result createFile(String bucketName, String folder, MultipartFile[] files) {
        String path = (StringUtil.isNoneEmpty(folder)?folder+"/":"/");
        if(StringUtil.isNoneEmpty(folder) && folder.lastIndexOf("/")>=0){
            path = StringUtil.isNoneEmpty(folder)?folder:"/";
        }
        FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
        try{
            for (MultipartFile file:files){
                FileInfo fileInfo = new FileInfo();
                fileInfo.setContentType(file.getContentType());
                String fullPath = path+file.getOriginalFilename();
                String newfullPath = path+"his/"+file.getOriginalFilename();
                fileHandler.minIORename(null,newfullPath,fullPath);
                fileInfo.setFileName(fullPath);
                fileInfo.setFileSize(file.getSize());
                fileHandler.minIOUpload(fileInfo,file.getInputStream());
            }
            return Result.ok();
        }  catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Result removeFile(String bucketName, String folder, String fileName) {
        String path = (StringUtil.isNoneEmpty(folder)?folder+"/":"/")+fileName;
        if(StringUtil.isNoneEmpty(folder) && folder.lastIndexOf("/")>=0){
            path = (StringUtil.isNoneEmpty(folder)?folder:"/")+fileName;
        }
        FileInfo fileInfo = new FileInfo();
        String fullPath = path;
        fileInfo.setFileName(fullPath);
        FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
        fileHandler.minIORemoveFile(fileInfo);
        return Result.ok();
    }

    @Override
    public Result pullFile(String bucketName, String folder, String fileName,OutputStream outputStream) {
        String path = (StringUtil.isNoneEmpty(folder)?folder+"/":"/")+fileName;
        if(StringUtil.isNoneEmpty(folder) && folder.lastIndexOf("/")>=0){
            path = (StringUtil.isNoneEmpty(folder)?folder:"/")+fileName;
        }
        FileInfo fileInfo = new FileInfo();
        String fullPath = path;
        fileInfo.setFileName(fullPath);
        FileHandler fileHandler = (FileHandler) ApplicationContextUtils.getBean("fileHandler");
        Result<InputStream> result = fileHandler.minIODownload(fileInfo);
        InputStream inputStream = result.getData();
        try {
            byte[] bytes = new byte[1024];
            int len = 0;
            while ((len=inputStream.read(bytes))>0) {
                outputStream.write(bytes,0,len);
            }
            outputStream.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return Result.ok();
    }
}
