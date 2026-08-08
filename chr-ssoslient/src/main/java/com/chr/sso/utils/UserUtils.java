package com.chr.sso.utils;

import com.alibaba.fastjson.JSON;
import com.chr.common.MyObjectUtils;
import com.chr.common.Request;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.common.utils.RsaUtil;
import com.chr.communication.http.HttpUtil;
import com.chr.sso.Constant;
import com.chr.sso.entity.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UserUtils
 * 2022/11/17 16:18
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Component
public class UserUtils {
    @Value("${sso.url}")
    private String authUrlPath;
    @Autowired
    private HttpUtil httpUtil;
    @Autowired
    private RsaUtil rsaUtil;
    //获取部分
    public Department userDepartment(String deptId){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"userCurrentDepartment";
        }else
            mUrl=authUrlPath+"/userCurrentDepartment";
        ResponseEntity re =  httpUtil.postJson(mUrl,null, Request.create(deptId));
        if(re.getCode()==200){
            Object data = re.getData();
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                String userData = rsaUtil.Decrypt(data.toString(), Constant.privateKey);
                Department department = objectMapper.readValue(userData,Department.class);
                return department;
            }catch (Exception e){
                return null;
            }
        }
        return null;
    }
    //获取用户组

    public UserInfo userInfo(String user){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"getUser";
        }else
            mUrl=authUrlPath+"/getUser";
        ResponseEntity re =  httpUtil.postJson(mUrl,null, Request.create(user));
        if(re.getCode()==200){
            Object data = re.getData();
            try {
                String userData = rsaUtil.Decrypt(data.toString(), Constant.privateKey);
                UserInfo userInfo =  MyObjectUtils.deserialize(userData,UserInfo.class);
                return userInfo;
            }catch (Exception e){
                return null;
            }
        }
        return null;
    }

    public UserInfo userInfoByMobile(String mobile){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"getUserInfoByMobile";
        }else
            mUrl=authUrlPath+"/getUserInfoByMobile";
        ResponseEntity re =  httpUtil.postJson(mUrl,null, Request.create(mobile));
        if(re.getCode()==200){
            Object data = re.getData();
            try {
                String userData = rsaUtil.Decrypt(data.toString(), Constant.privateKey);
                UserInfo userInfo =  MyObjectUtils.deserialize(userData,UserInfo.class);
                return userInfo;
            }catch (Exception e){
                return null;
            }
        }
        return null;
    }



    public List<UserInfo> userInfoByUserGrp(String userGrp){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"bpm-user/guest/queryUsersByUserGrp";
        }else
            mUrl=authUrlPath+"/bpm-user/guest/queryUsersByUserGrp";
        String re =  httpUtil.post(mUrl,null, Request.create(userGrp));

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        try {
            ResponseEntity<List<UserInfo>> responseEntity =  objectMapper.readValue(re, new TypeReference<ResponseEntity<List<UserInfo>>>() {
            });
            if(responseEntity.getCode()==200){
                try {
                    List<UserInfo> data = responseEntity.getData();
                    return data;
                }catch (Exception e){
                    return new ArrayList<>();
                }
            }
        } catch (JsonProcessingException e) {
            throw new BussinessException("解析用户报错"+e.getMessage());
        }
        return new ArrayList<>();
    }

    public List<UserInfo> userInfoByUserJobAndDept(String deptId,String jobId){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"bpm-user/guest/selectByCurrUserDeptIdAndJobId";
        }else
            mUrl=authUrlPath+"/bpm-user/guest/selectByCurrUserDeptIdAndJobId";
        Map<String,String> map = new HashMap<>();
        map.put("jobId",jobId);
        map.put("deptId",deptId);
        String re =  httpUtil.post(mUrl,null, Request.create(map));

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        try {
            ResponseEntity<List<UserInfo>> responseEntity =  objectMapper.readValue(re, new TypeReference<ResponseEntity<List<UserInfo>>>() {
            });
            if(responseEntity.getCode()==200){
                try {
                    List<UserInfo> data = responseEntity.getData();
                    return data;
                }catch (Exception e){
                    return new ArrayList<>();
                }
            }
        } catch (JsonProcessingException e) {
            throw new BussinessException("解析用户报错"+e.getMessage());
        }
        return new ArrayList<>();
    }

    ///guest/selectByCurrUserDeptIdAndJobId
    public List<UserInfo> userInfoByDeptId(String dept){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"bpm-user/guest/deptUser";
        }else
            mUrl=authUrlPath+"/bpm-user/guest/deptUser";
        String re =  httpUtil.post(mUrl,null, Request.create(dept));

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
            ResponseEntity<List<UserInfo>> responseEntity =  objectMapper.readValue(re, new TypeReference<ResponseEntity<List<UserInfo>>>() {
            });

            if(responseEntity.getCode()==200){
                try {
                    List<UserInfo> data = responseEntity.getData();
                    return data;
                }catch (Exception e){
                    return new ArrayList<>();
                }
            }
        } catch (JsonProcessingException e) {
            throw new BussinessException("解析用户报错"+e.getMessage());
        }
        return new ArrayList<>();
    }
    //获取组织信息
    //获取其他用户信息

    //获取用户角色字段
    public FieldRoleAuthority userRoleColumns(String userName,String bizCode, String dbName,String tableName){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"getColumns";
        }else
            mUrl=authUrlPath+"/getColumns";
        ColumnRole columnRole = new ColumnRole();
        columnRole.setUserName(userName);
        columnRole.setBizCode(bizCode);
        columnRole.setDbName(dbName);
        columnRole.setTableName(tableName);
        String json = MyObjectUtils.serialize(columnRole);
        String rsaJson = null;
        try {
            rsaJson = rsaUtil.Encrypt(json,Constant.publicKey);
        } catch (Exception e) {
            throw new BussinessException("加密报错"+e.getMessage());
        }
        if(rsaJson==null)
            return new FieldRoleAuthority(false);
        String re =  httpUtil.post(mUrl,null, Request.create(rsaJson));
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
            ResponseEntity<FieldRoleAuthority> responseEntity =  objectMapper.readValue(re, new TypeReference<ResponseEntity<FieldRoleAuthority>>() {});

            if(responseEntity.getCode()==200){
                try {
                    FieldRoleAuthority fieldRoleAuthority =  responseEntity.getData();
                    return fieldRoleAuthority;
                }catch (Exception e){
                    return new FieldRoleAuthority(false);
                }
            }
        } catch (JsonProcessingException e) {
            throw new BussinessException("解析字段报错"+e.getMessage());
        }
        return new FieldRoleAuthority(false);
    }



    public Result createBatchMenu(List<MenuInfo> menuInfos){
        String mUrl = "";
        if(authUrlPath.endsWith("/")){
            mUrl =authUrlPath+"menu/guest/imp-batch-menu";
        }else
            mUrl=authUrlPath+"/menu/guest/imp-batch-menu";
        String re =  httpUtil.post(mUrl,null, Request.create(menuInfos));

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
            ResponseEntity<String> responseEntity =  objectMapper.readValue(re, new TypeReference<ResponseEntity<String>>() {
            });

            if(responseEntity.getCode()==200){
                return Result.ok();
            }else {
                return Result.failure(responseEntity.getData());
            }
        } catch (JsonProcessingException e) {
            throw new BussinessException("解析用户报错"+e.getMessage());
        }
    }
}
