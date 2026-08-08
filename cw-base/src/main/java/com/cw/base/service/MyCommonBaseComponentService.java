package com.cw.base.service;

import com.chr.common.result.Result;
import com.cw.base.model.ComponentBaseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.OutputStream;

/**
 * @Author: wanghao
 * @Description: MyCommonBaseComponentService
 * @Date: Create in 16:02 2024/1/4
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface MyCommonBaseComponentService  extends BaseComponentService<ComponentBaseEntity>{
    Result createFile(String bucketName, String folder, MultipartFile[] file);
    Result removeFile(String bucketName,String folder,String fileName);
    Result pullFile(String bucketName, String folder, String fileName, OutputStream outputStream);
}
