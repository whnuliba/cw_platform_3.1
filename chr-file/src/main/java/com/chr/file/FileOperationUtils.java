package com.chr.file;

import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.Result;
import com.chr.file.io.FileHandlerImpl;
import com.chr.file.storage.FtpInfo;
import com.chr.file.storage.MultipartFtpInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * FileOperationUtils
 * 2022/10/27 8:56
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class FileOperationUtils {
   public static Result  upload(FileInfo fileInfo, MultipartFile file){
        try {
            if(fileInfo ==null)
                throw new BussinessException("文件信息不能为空");
            // 上传并返回新文件名称
            FileHandler fileHandler = new FileHandlerImpl();
            String fileName = file.getOriginalFilename();
            fileInfo.setFileSize(file.getSize());
            //获得文件名后缀
            String extension =file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            if(!StringUtil.isNoneEmpty(fileInfo.getFileName()))
                fileInfo.setFileName(fileName);
            else {
                if(fileInfo.getFileName().endsWith(extension))
                    fileInfo.setFileName(fileInfo.getFileName());
                else fileInfo.setFileName(fileInfo.getFileName()+extension);
            }
            fileInfo.setContentType(file.getContentType());
            fileInfo.setFileType(extension);
            fileHandler.upload(fileInfo,file.getInputStream());
            return Result.ok(fileInfo);
        } catch (Exception e) {
           throw new BussinessException("文件上传失败");
        }
    }

    public static Result upload(FileInfo fileInfo, FtpInfo ftpInfo, MultipartFile file){
        try {
            if(fileInfo ==null)
                throw new BussinessException("文件信息不能为空");
            if(ftpInfo==null)
                throw new BussinessException("FTP信息不能为空");
            ftpInfo.setHost(Optional.ofNullable(ftpInfo.getHost()).orElse("localhost"));
            ftpInfo.setPort(ftpInfo.getPort()==0?21:ftpInfo.getPort());
            // 上传并返回新文件名称
            FileHandler fileHandler = new FileHandlerImpl();
            String fileName = file.getOriginalFilename();
            //获得文件名后缀
            String extension =file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            if(!StringUtil.isNoneEmpty(fileInfo.getFileName()))
                 fileInfo.setFileName(fileName);
            else {
                if(fileInfo.getFileName().endsWith(extension))
                   fileInfo.setFileName(fileInfo.getFileName());
                else fileInfo.setFileName(fileInfo.getFileName()+extension);
            }
            fileInfo.setContentType(file.getContentType());
            fileInfo.setFileType(extension);
            fileInfo.setFileSize(file.getSize());
            fileHandler.upload(fileInfo,ftpInfo,file.getInputStream());
            return Result.ok(fileInfo);
        } catch (Exception e) {
            throw new BussinessException("文件上传失败");
        }
    }


    public static Result  upload(FileInfo fileInfo, MultipartFile [] files){
        try {
            if(fileInfo ==null)
                throw new BussinessException("文件信息不能为空");
            List<FileInfo> fileInfos = new ArrayList<>();
            // 上传并返回新文件名称
            for(MultipartFile file:files){
                FileInfo fileInfo1 = new FileInfo();
                FileHandler fileHandler = new FileHandlerImpl();
                String fileName = file.getOriginalFilename();
                fileInfo1.setFileSize(file.getSize());
                //获得文件名后缀
                String extension =file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
                fileInfo.setFileName(fileName);
                fileInfo.setContentType(file.getContentType());
                fileInfo.setFileType(extension);
                fileHandler.upload(fileInfo,file.getInputStream());
                BeanUtils.copyProperties(fileInfo,fileInfo1);
                fileInfos.add(fileInfo1);
            }
            return Result.ok(fileInfo);
        } catch (Exception e) {
            throw new BussinessException("文件上传失败");
        }
    }

    public static Result upload(FileInfo fileInfo, FtpInfo ftpInfo, MultipartFile [] files){
        try {
            if(fileInfo ==null)
                throw new BussinessException("文件信息不能为空");
            if(ftpInfo==null)
                throw new BussinessException("FTP信息不能为空");
            List<MultipartFtpInfo> multipartFtpInfos = new ArrayList<>();
            List<FileInfo> fileInfos = new ArrayList<>();
            FileHandler fileHandler = new FileHandlerImpl();

            // 上传并返回新文件名称
            for(MultipartFile file:files){
                MultipartFtpInfo multipartFtpInfo = new MultipartFtpInfo();
                FileInfo fileInfo1 = new FileInfo();
                ftpInfo.setHost(Optional.ofNullable(ftpInfo.getHost()).orElse("localhost"));
                ftpInfo.setPort(ftpInfo.getPort()==0?21:ftpInfo.getPort());
                // 上传并返回新文件名称
                String fileName = file.getOriginalFilename();
                //获得文件名后缀
                String extension =file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
                fileInfo.setFileName(fileName);
                fileInfo1.setFileSize(file.getSize());

                fileInfo.setContentType(file.getContentType());
                fileInfo.setFileType(extension);
                BeanUtils.copyProperties(fileInfo,fileInfo1);
                multipartFtpInfo.setFileInfo(fileInfo1);
                multipartFtpInfo.setInputStream(file.getInputStream());
                multipartFtpInfos.add(multipartFtpInfo);
                fileInfos.add(fileInfo1);
            }
            fileHandler.upload(ftpInfo,multipartFtpInfos);
            return Result.ok(fileInfo);
        } catch (Exception e) {
            throw new BussinessException("文件上传失败");
        }
    }
    public static Result download(FileInfo fileInfo,OutputStream outputStream) {
        FileHandler fileHandler = new FileHandlerImpl();
        try {
            fileHandler.download(fileInfo,outputStream);
            return Result.ok(fileInfo);
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }
    }
    public static Result download(FileInfo fileInfo, FtpInfo ftpInfo, OutputStream outputStream) throws IOException {
        if(fileInfo ==null)
            throw new BussinessException("文件信息不能为空");
        if(ftpInfo==null)
            throw new BussinessException("FTP信息不能为空");
        ftpInfo.setHost(Optional.ofNullable(ftpInfo.getHost()).orElse("localhost"));
        ftpInfo.setPort(ftpInfo.getPort()==0?21:ftpInfo.getPort());
        FileHandler fileHandler = new FileHandlerImpl();
        try {
            fileHandler.download(fileInfo,ftpInfo,outputStream);
            return Result.ok(fileInfo);
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }
    }

    public static Result deleteFile(FileInfo fileInfo, FtpInfo ftpInfo){
        if(fileInfo ==null)
            throw new BussinessException("文件信息不能为空");
        if(ftpInfo==null)
            throw new BussinessException("FTP信息不能为空");
        ftpInfo.setHost(Optional.ofNullable(ftpInfo.getHost()).orElse("localhost"));
        ftpInfo.setPort(ftpInfo.getPort()==0?21:ftpInfo.getPort());
        FileHandler fileHandler = new FileHandlerImpl();
        try {
            fileHandler.delete(fileInfo,ftpInfo);
            return Result.ok(fileInfo);
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }
    }
    public static Result deleteFile(FileInfo fileInfo){
        if(fileInfo ==null)
            throw new BussinessException("文件信息不能为空");
        FileHandler fileHandler = new FileHandlerImpl();
        try {
            fileHandler.delete(fileInfo);
            return Result.ok(fileInfo);
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }
    }
}
