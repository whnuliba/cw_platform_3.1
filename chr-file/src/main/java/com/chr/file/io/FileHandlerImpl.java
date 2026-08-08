package com.chr.file.io;

import com.chr.common.Assert;
import com.chr.common.StringUtil;
import com.chr.common.result.Result;
import com.chr.communication.ftp.FTPUtils;
import com.chr.file.FileHandler;
import com.chr.file.FileInfo;
import com.chr.file.config.MinioProperties;
import com.chr.file.storage.FtpInfo;
import com.chr.file.storage.MultipartFtpInfo;
import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * FileHandlerImpl
 * 2022/10/26 12:37
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class FileHandlerImpl implements FileHandler {
    private final static String DEFAULT_CLASS="default";
    private final static String DEFAULT_GROUP="default";
    private final static String DEFAULT_ORG="default";
    private MinioProperties minioProperties;
    private MinioClient minioClient;

    public MinioClient getMinioClient() {
        return minioClient;
    }

    public void setMinioClient(MinioProperties minioProperties) {
        this.minioClient =MinioClient.builder().endpoint(minioProperties.getUrl()).credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey()).build();
    }

    public FileHandlerImpl(MinioProperties minioProperties) {
        this.minioProperties = minioProperties;
        this.setMinioClient(minioProperties);
    }

    public FileHandlerImpl(String url,String accessKey,String secretKey,String bucketName) {
        MinioProperties properties = new MinioProperties();
        properties.setAccessKey(accessKey);
        properties.setUrl(url);
        properties.setBucketName(bucketName);
        properties.setSecretKey(secretKey);
        this.minioProperties = properties;
        this.setMinioClient(properties);
    }

    public FileHandlerImpl() {
    }

    @Override
    public Result upload(FileInfo fileInfo, InputStream inputStream) throws Exception {
        if(fileInfo ==null)
            throw new Exception("文件信息不能为空");
        if(inputStream ==null)
            throw new Exception("文件流不能为空");
        Assert.notEmpty(fileInfo.getFilePath(),"路径为空");
        Assert.notEmpty(fileInfo.getFileName(),"文件名为空");
        Assert.notEmpty(fileInfo.getFileType(),"文件类型为空");
        fileInfo.setFileGroup(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_GROUP));
        fileInfo.setFileOrg(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_ORG));
        fileInfo.setClassName(Optional.ofNullable(fileInfo.getClassName()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName2(Optional.ofNullable(fileInfo.getClassName2()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName3(Optional.ofNullable(fileInfo.getClassName3()).orElse(DEFAULT_CLASS));

        if(inputStream instanceof FileInputStream){
            FileInputStream fileInputStream = (FileInputStream) inputStream;
            File file = new File(fileInfo.getFilePath());
            if(!file.exists()){
                if(!file.mkdirs())
                    throw new Exception("创建文件加失败");
            }
            String fullFileName = fileInfo.getFilePath()+ File.separator+fileInfo.getFileName();
            File file1 = new File(fullFileName);
            if(file1.exists()){
                //若文件已经存在，归档到当前目录下的bak
                File file2  = new File(fileInfo.getFilePath()+File.separator+"history");
                if(!file2.exists()) {
                    if(!file2.mkdir())
                        throw new Exception("创建归档目录失败");
                }
                InputStream is = null;
                OutputStream os = null;
                try {
                    is = new FileInputStream(file1);
                    os = new FileOutputStream(new File(fileInfo.getFilePath()+File.separator+"history"+File.separator+System.nanoTime()+"_"+fileInfo.getFileName()));
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = is.read(buffer)) > 0) {
                        os.write(buffer, 0, length);
                    }
                } finally {
                    is.close();
                    os.close();
                }
                file1.delete();
            }
            file1.createNewFile();
            OutputStream os = null;
            try{
                os =new FileOutputStream(file1);
                byte[] buffer = new byte[1024];
                int length;
                while ((length = fileInputStream.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
            }finally {
                fileInputStream.close();
                os.close();
            }
        }
        return Result.ok(true);
    }

    @Override
    public Result upload(FileInfo fileInfo, FtpInfo ftpInfo, InputStream inputStream) throws Exception {
        if(fileInfo ==null)
            throw new Exception("文件信息不能为空");
        if(inputStream ==null)
            throw new Exception("文件流不能为空");
        Assert.notEmpty(fileInfo.getFilePath(),"路径为空");
        Assert.notEmpty(fileInfo.getFileName(),"文件名为空");
        Assert.notEmpty(fileInfo.getFileType(),"文件类型为空");
        fileInfo.setFileGroup(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_GROUP));
        fileInfo.setFileOrg(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_ORG));
        fileInfo.setClassName(Optional.ofNullable(fileInfo.getClassName()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName2(Optional.ofNullable(fileInfo.getClassName2()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName3(Optional.ofNullable(fileInfo.getClassName3()).orElse(DEFAULT_CLASS));
        FTPUtils ftpUtils = new FTPUtils(ftpInfo.getHost(),ftpInfo.getPort(),ftpInfo.getUsername(),ftpInfo.getPassword(),ftpInfo.getTimeOut());
        if(ftpUtils.existFile(fileInfo.getFilePath(),fileInfo.getFileName())){
            if(!ftpUtils.rename(fileInfo.getFilePath(),fileInfo.getFileName(),fileInfo.getFilePath()+File.separator+"history","history"+File.separator+System.nanoTime()+"_"+fileInfo.getFileName())){
                throw new Exception("历史文件归档失败");
            }
        }
        if(!ftpUtils.uploadFile(fileInfo.getFilePath(),  fileInfo.getFileName(), inputStream)){
            throw new Exception("上传FTP文件失败");
        }
        ftpUtils.logoutAndClose();
        return Result.ok(true);
    }

    @Override
    public Result upload(FtpInfo ftpInfo, List<MultipartFtpInfo> multipartFtpInfos) throws Exception {
        if(ftpInfo ==null)
            throw new Exception("ftp信息不能为空");
        if(multipartFtpInfos ==null)
            throw new Exception("文件流信息不能为空");
        FTPUtils ftpUtils = new FTPUtils(ftpInfo.getHost(),ftpInfo.getPort(),ftpInfo.getUsername(),ftpInfo.getPassword(),ftpInfo.getTimeOut());

        for (MultipartFtpInfo multipartFtpInfo:multipartFtpInfos){
            FileInfo fileInfo = multipartFtpInfo.getFileInfo();
            InputStream inputStream = multipartFtpInfo.getInputStream();
            Assert.notEmpty(fileInfo.getFilePath(),"路径为空");
            Assert.notEmpty(fileInfo.getFileName(),"文件名为空");
            Assert.notEmpty(fileInfo.getFileType(),"文件类型为空");
            fileInfo.setFileGroup(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_GROUP));
            fileInfo.setFileOrg(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_ORG));
            fileInfo.setClassName(Optional.ofNullable(fileInfo.getClassName()).orElse(DEFAULT_CLASS));
            fileInfo.setClassName2(Optional.ofNullable(fileInfo.getClassName2()).orElse(DEFAULT_CLASS));
            fileInfo.setClassName3(Optional.ofNullable(fileInfo.getClassName3()).orElse(DEFAULT_CLASS));
            if(ftpUtils.existFile(fileInfo.getFilePath(),fileInfo.getFileName())){
                if(!ftpUtils.rename(fileInfo.getFilePath(),fileInfo.getFileName(),fileInfo.getFilePath()+File.separator+"history","history"+File.separator+System.nanoTime()+"_"+fileInfo.getFileName())){
                    throw new Exception("历史文件归档失败");
                }
            }
            if(!ftpUtils.uploadFile(fileInfo.getFilePath(),  fileInfo.getFileName(), inputStream)){
                throw new Exception("上传FTP文件失败");
            }
        }
        ftpUtils.logoutAndClose();
        return Result.ok(true);
    }

    @Override
    public Result download(FileInfo fileInfo,OutputStream outputStream) throws Exception {
        Assert.notEmpty(fileInfo.getFilePath(),"路径为空");
        Assert.notEmpty(fileInfo.getFileName(),"文件名为空");
        Assert.notEmpty(fileInfo.getFileType(),"文件类型为空");
        fileInfo.setFileGroup(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_GROUP));
        fileInfo.setFileOrg(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_ORG));
        fileInfo.setClassName(Optional.ofNullable(fileInfo.getClassName()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName2(Optional.ofNullable(fileInfo.getClassName2()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName3(Optional.ofNullable(fileInfo.getClassName3()).orElse(DEFAULT_CLASS));
        String fullFileName = fileInfo.getFilePath() + File.separator + fileInfo.getFileName();
        File file1 = new File(fullFileName);
        if (file1.exists()) {
            InputStream is = null;
            OutputStream os = null;
            try {
                is = new FileInputStream(file1);
                fileInfo.setFileSize(is.available());
                os = outputStream;
                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
            } finally {
                is.close();
            }
            return null;
        }
        return Result.ok(true);
    }

    @Override
    public Result download(FileInfo fileInfo, FtpInfo ftpInfo, OutputStream outputStream) throws Exception {
        Assert.notEmpty(fileInfo.getFilePath(),"路径为空");
        Assert.notEmpty(fileInfo.getFileName(),"文件名为空");
        Assert.notEmpty(fileInfo.getFileType(),"文件类型为空");
        fileInfo.setFileGroup(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_GROUP));
        fileInfo.setFileOrg(Optional.ofNullable(fileInfo.getFileGroup()).orElse(DEFAULT_ORG));
        fileInfo.setClassName(Optional.ofNullable(fileInfo.getClassName()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName2(Optional.ofNullable(fileInfo.getClassName2()).orElse(DEFAULT_CLASS));
        fileInfo.setClassName3(Optional.ofNullable(fileInfo.getClassName3()).orElse(DEFAULT_CLASS));
        FTPUtils ftpUtils = new FTPUtils(ftpInfo.getHost(),ftpInfo.getPort(),ftpInfo.getUsername(),ftpInfo.getPassword(),ftpInfo.getTimeOut());
        if(ftpUtils.existFile(fileInfo.getFilePath(),fileInfo.getFileName())){
            ftpUtils.download(fileInfo.getFilePath(),fileInfo.getFileName(),outputStream);
        }
        return Result.ok(true);
    }

    @Override
    public Result delete(FileInfo fileInfo, FtpInfo ftpInfo) throws Exception {
        FTPUtils ftpUtils = new FTPUtils(ftpInfo.getHost(),ftpInfo.getPort(),ftpInfo.getUsername(),ftpInfo.getPassword(),ftpInfo.getTimeOut());
        if(ftpUtils.existFile(fileInfo.getFilePath(),fileInfo.getFileName())){
            if(!ftpUtils.rename(fileInfo.getFilePath(),fileInfo.getFileName(),fileInfo.getFilePath()+File.separator+"history","history"+File.separator+System.nanoTime()+"_"+fileInfo.getFileName())){
                throw new Exception("归档删除失败");
            }
        }
        ftpUtils.logoutAndClose();
        return Result.ok(true);
    }

    @Override
    public Result delete(FileInfo fileInfo) throws Exception {
        if(fileInfo ==null)
            throw new Exception("文件信息不能为空");
        Assert.notEmpty(fileInfo.getFilePath(),"路径为空");
        Assert.notEmpty(fileInfo.getFileName(),"文件名为空");
        Assert.notEmpty(fileInfo.getFileType(),"文件类型为空");
        File file = new File(fileInfo.getFilePath());
        if(!file.exists()){
            if(!file.mkdirs())
                throw new Exception("创建文件加失败");
        }
        String fullFileName = fileInfo.getFilePath()+ File.separator+fileInfo.getFileName();
        File file1 = new File(fullFileName);
        if(file1.exists()){
            //若文件已经存在，归档到当前目录下的bak
            File file2  = new File(fileInfo.getFilePath()+File.separator+"history");
            if(!file2.exists()) {
                if(!file2.mkdir())
                    throw new Exception("创建归档目录失败");
            }
            InputStream is = null;
            OutputStream os = null;
            try {
                is = new FileInputStream(file1);
                os = new FileOutputStream(new File(fileInfo.getFilePath()+File.separator+"history"+File.separator+System.nanoTime()+"_"+fileInfo.getFileName()));
                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
            } finally {
                is.close();
                os.close();
            }
            file1.delete();
        }
        return Result.ok(true);
    }

    @Override
    public Result minIOUpload(FileInfo fileInfo, InputStream inputStream) {
        String fileName = fileInfo.getFileName();
        PutObjectArgs args = PutObjectArgs.builder()
                .bucket(StringUtil.isNoneEmpty(fileInfo.getFileGroup())?fileInfo.getFileGroup():this.minioProperties.getBucketName())
                .object(fileName)
                .stream(inputStream, fileInfo.getFileSize(), -1)
                .contentType(fileInfo.getContentType())
                .userMetadata(fileInfo.getUserMeta())
                .extraHeaders(fileInfo.getExtraHeaders())
                .extraQueryParams(fileInfo.getExtraQueryParams())
                .build();
        try {
            minioClient.putObject(args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Result.ok();
    }

    @Override
    public Result minIOUpload(MultipartFile[] files) {

        for (MultipartFile file : files) {
            String fileName = file.getOriginalFilename();
            PutObjectArgs args = null;
            try {
                args = PutObjectArgs.builder()
                        .bucket( this.minioProperties.getBucketName())
                        .object(fileName)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build();
                minioClient.putObject(args);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return Result.ok();

    }
    @Override
    public Result<InputStream> minIODownload(FileInfo fileInfo) {
        try {
            InputStream inputStream = minioClient.getObject(GetObjectArgs.builder()
                    .bucket(StringUtil.isNoneEmpty(fileInfo.getFileGroup())?fileInfo.getFileGroup():this.minioProperties.getBucketName())
                    .object(fileInfo.getFileName()).extraQueryParams(fileInfo.getExtraQueryParams())
                    .build());
            return Result.ok(inputStream);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Result<InputStream> minIORemoveFile(FileInfo fileInfo) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder().
                    bucket(StringUtil.isNoneEmpty(fileInfo.getFileGroup())?fileInfo.getFileGroup():this.minioProperties.getBucketName())
                    .object(fileInfo.getFileName())
                    .extraHeaders(fileInfo.getExtraHeaders())
                    .extraQueryParams(fileInfo.getExtraQueryParams())
                    .build());
        }catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Result.ok();
    }

    @Override
    public Result<List<String>> minIOBuckets() {
        try {
            List<Bucket> buckets  =  minioClient.listBuckets();
            List<String> bucketNams = new ArrayList<>();
            bucketNams.addAll( buckets.stream().map(c->c.name()).collect(Collectors.toList()));
            return Result.ok(bucketNams);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Result<List<BucketItem>> minIOObjects(String bucket,String prefix,boolean recursive, Map<String,String> extraHeaders,Map<String,String> extraQueryParams) {
        if(prefix.indexOf("\\")>-1)
            prefix.replace("\\","/");
        if(StringUtil.isNoneEmpty(prefix) && prefix.indexOf("/")==-1)
            prefix+="/";
        Iterable<io.minio.Result<Item>>  results=  minioClient.listObjects(ListObjectsArgs.builder()
                .bucket(bucket)
                .prefix(prefix).recursive(recursive)
                .includeUserMetadata(true)
                .extraHeaders(extraHeaders)
                .extraQueryParams(extraQueryParams)
                .fetchOwner(true)
                .build());
        List<BucketItem> files = new ArrayList<>(Collections.emptyList());
        try {
            //CW_PMS_BASE_SUPPLIER/s_0003/013890d005a04fd687d2fad9c65adeb9-TH2.png
            for (io.minio.Result<Item> result : results) {
                BucketItem file = new BucketItem();
                Item item = result.get();
                //是否为文件夹
                boolean isDir = item.isDir();
                int i = item.objectName().lastIndexOf("/");
                file.setFileName(isDir?null:item.objectName().substring(i+1));
                file.setFullFileName(isDir?null:item.objectName());
                String folderNameStr = "";
                if(isDir){
                    //item.objectName().lastIndexOf()
                    String folderStr = item.objectName().substring(0,i);
                    folderNameStr = folderStr.substring(folderStr.lastIndexOf("/")+1);
                }
                file.setFolderName(isDir?folderNameStr:null);
                file.setFullFolderName(isDir?item.objectName():null);
                file.setFileType(!isDir?item.objectName().substring(item.objectName().lastIndexOf(".")+1):"folder");
                file.setDepartName(item.objectName().substring(0,item.objectName().indexOf("/")));
                file.setFolder(isDir);
                file.setLastModifyDate(isDir?null:item.lastModified().toLocalDateTime());
                file.setUserMeta(item.userMetadata());
                file.setSize(item.size());
                file.setId(item.etag());
                file.setDisplayName(item.owner()==null?null:item.owner().displayName());
                files.add(file);
            }
            return Result.ok(files);
        }catch (Exception ex){
            throw new RuntimeException(ex);
        }

    }

    @Override
    public Result minIORename(String bucketName , String newFileName, String oldFileName) {

        String bucket = StringUtil.isNoneEmpty(bucketName)?bucketName:this.minioProperties.getBucketName();
        CopySource copySource = CopySource.builder()
                .bucket(bucket)
                .object(oldFileName)
                .build();
        StatObjectResponse isExistsFile = null;
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(bucket).object(oldFileName).build());
        } catch (ErrorResponseException e) {
            //文件不存在
            return Result.ok();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            minioClient.copyObject(CopyObjectArgs.builder().bucket(bucket)
                    .source(copySource)
                    .object(newFileName)
                    .build());
            return Result.ok();
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean minioExistsFile(String bucketName, String fileName) {
        String bucket = StringUtil.isNoneEmpty(bucketName)?bucketName:this.minioProperties.getBucketName();
        CopySource copySource = CopySource.builder()
                .bucket(bucket)
                .object(fileName)
                .build();
        StatObjectResponse isExistsFile = null;
        try {
            minioClient.statObject(StatObjectArgs.builder().bucket(bucket).object(fileName).build());
            return true;
        } catch (ErrorResponseException e) {
            //文件不存在
            return false;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean minioExistsBucket(String bucketName) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
