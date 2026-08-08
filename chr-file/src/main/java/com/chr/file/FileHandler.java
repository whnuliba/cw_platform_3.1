package com.chr.file;

import com.chr.common.result.Result;
import com.chr.file.io.BucketItem;
import com.chr.file.storage.FtpInfo;
import com.chr.file.storage.MultipartFtpInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * FileHandler
 * 2022/10/26 12:19
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public interface FileHandler {
    Result upload(FileInfo fileInfo, InputStream inputStream) throws Exception;

    Result upload(FileInfo fileInfo, FtpInfo ftpInfo, InputStream inputStream) throws Exception;

    Result upload(FtpInfo ftpInfo, List<MultipartFtpInfo> multipartFtpInfos) throws Exception;


    Result download(FileInfo fileInfo, OutputStream outputStream) throws Exception;
    Result download(FileInfo fileInfo, FtpInfo ftpInfo, OutputStream outputStream) throws Exception;

    Result delete(FileInfo fileInfo, FtpInfo ftpInfo) throws Exception;

    Result delete(FileInfo fileInfo) throws Exception;
    Result minIOUpload(FileInfo fileInfo,InputStream inputStream);
    Result minIOUpload(MultipartFile[] multipartFtpInfos);

    Result<InputStream> minIODownload(FileInfo fileInfo);
    Result<InputStream> minIORemoveFile(FileInfo fileInfo);

    Result<List<String>> minIOBuckets();
    Result<List<BucketItem>> minIOObjects(String bucket, String prefix, boolean recursive, Map<String,String> extraHeaders,
                                          Map<String,String> extraQueryParams);
    Result minIORename(String bucketName ,String newFileName,String oldFileName);
    boolean minioExistsFile(String bucketName ,String fileName);
    boolean minioExistsBucket(String bucketName);

}
