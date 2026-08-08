package com.chr.file.controller;

import com.chr.base.BaseController;
import com.chr.common.Assert;
import com.chr.common.ErrorCode;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.result.Result;
import com.chr.file.FileInfo;
import com.chr.file.FileOperationUtils;
import com.chr.file.mapper.FileInfoMapper;
import com.chr.file.service.FileInfoService;
import com.chr.file.storage.FtpInfo;
import com.chr.sso.annotation.Anonymous;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * FileController
 * 2022/10/27 17:36
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@RestController
@RequestMapping("file")
public class FileController extends BaseController<FileInfoService, FileInfo> {
    @Autowired
    private FileInfoService fileInfoService;
    @Autowired
    private FileInfoMapper fileInfoMapper;
    @Override
    protected FileInfoService service() {
        return fileInfoService;
    }
    @Value("${file.rootPath:root}")
    private String rootPath;

    @Value("${file.ftp.enable:false}")
    private boolean ftpEnable;
    @Value("${file.ftp.host:localhost}")
    private String host;
    @Value("${file.ftp.port:21}")
    private int port;
    @Value("${file.ftp.user:admin}")
    private String userName;
    @Value("${file.ftp.password:admin}")
    private String password;
    @Value("${file.ftp.timeout:300000}")
    private int timeOut;
    @PostMapping("upload")
    public ResponseEntity uploadFiles(@RequestParam(name = "filePath",required=false)String filePath,
                                      @RequestParam(name = "aliasName",required=false)String aliasName,
                                      @RequestParam(name = "fileName",required=false)String fileName,
                                      @RequestParam(name = "className",required=false)String className,
                                      @RequestParam(name = "fileGroup",required=false)String fileGroup,
                                      @RequestParam(name = "fileOrg",required=false)String fileOrg,
                                      @RequestParam("file") MultipartFile file) throws Exception {
        try {

            //查询当前文件
            if(!StringUtil.isNoneEmpty(fileName))
                throw new BussinessException("文件名为空");
            String extension =file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            String fn = fileName;
            if(!fileName.endsWith(extension)){
                fn=fn+extension;
            }
            com.chr.file.model.FileInfo f=   fileInfoMapper.selectByFileName(fn);
            // 上传并返回新文件名称
            FileInfo fileInfo = new FileInfo();
            fileInfo.setId(f==null?null:f.getId());
            String path = rootPath;
            if(!path.startsWith("/")&&!path.startsWith("\\"))
                path= File.separator+path;
            if(StringUtil.isNoneEmpty(filePath))
            {
                if(!filePath.startsWith("/")&&!filePath.startsWith("\\")){
                    path =  path+File.separator+filePath;
                }else
                    path =   path+filePath;
            }else {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMM");
                String innerPath =simpleDateFormat.format(new Date());
                path =   path+File.separator+innerPath;
            }
            fileInfo.setFilePath(path);
            fileInfo.setFileName(fileName);
            fileInfo.setFileGroup(fileGroup);
            fileInfo.setAliasName(aliasName);
            fileInfo.setClassName(className);
            fileInfo.setFileOrg(fileOrg);
            fileInfo.setFilePath(path);
            Result<FileInfo> result = Result.ok(false);
            if(ftpEnable){
                FtpInfo ftpInfo = new FtpInfo();
                ftpInfo.setPort(port);
                ftpInfo.setUsername(userName);
                ftpInfo.setPassword(password);
                ftpInfo.setHost(host);
                ftpInfo.setTimeOut(timeOut);
                result = FileOperationUtils.upload(fileInfo,ftpInfo,file);
            }else {
                result = FileOperationUtils.upload(fileInfo,file);
            }
            if(result.isSuccess()){
                fileInfoService.save(result.getData());
                return ResponseEntity.success("ok");
            }
            return ResponseEntity.error("文件上传失败");
        } catch (Exception e) {
            return ResponseEntity.error("文件上传失败:"+e.getMessage());
        }
    }

    @PostMapping("download")
    public ResponseEntity download(@RequestBody Request<String> data, HttpServletResponse response) throws IOException {
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        com.chr.file.model.FileInfo fileInfo =  fileInfoService.getFileInfo(data.getData());
        if (fileInfo ==null)
            throw new BussinessException("文件不存在");
        OutputStream outputStream = response.getOutputStream();
        try {
            setHeaders(fileInfo,response);
            FileInfo fileInfo1 = new FileInfo();
            BeanUtils.copyProperties(fileInfo,fileInfo1);
            if(ftpEnable) {
                FtpInfo ftpInfo = new FtpInfo();
                ftpInfo.setPort(port);
                ftpInfo.setUsername(userName);
                ftpInfo.setPassword(password);
                ftpInfo.setHost(host);
                ftpInfo.setTimeOut(timeOut);
                FileOperationUtils.download(fileInfo1,ftpInfo,outputStream);
            }else {
                FileOperationUtils.download(fileInfo1,outputStream);
            }
            outputStream.flush();
            return ResponseEntity.success();
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }finally {
            outputStream.close();
        }
    }

    @Anonymous
    @GetMapping("download-file")
    public ResponseEntity download(@RequestParam("id") String id, HttpServletResponse response) throws IOException {
        Assert.notEmpty(id,"文件参数不能为空");
        com.chr.file.model.FileInfo fileInfo =  fileInfoService.getFileInfo(id);
        if (fileInfo ==null)
            throw new BussinessException("文件不存在");
        OutputStream outputStream = response.getOutputStream();
        try {
            setHeaders(fileInfo,response);
            FileInfo fileInfo1 = new FileInfo();
            BeanUtils.copyProperties(fileInfo,fileInfo1);
            if(ftpEnable) {
                FtpInfo ftpInfo = new FtpInfo();
                ftpInfo.setPort(port);
                ftpInfo.setUsername(userName);
                ftpInfo.setPassword(password);
                ftpInfo.setHost(host);
                ftpInfo.setTimeOut(timeOut);
                FileOperationUtils.download(fileInfo1,ftpInfo,outputStream);
            }else {
                FileOperationUtils.download(fileInfo1,outputStream);
            }
            outputStream.flush();
            return ResponseEntity.success();
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }finally {
            outputStream.close();
        }
    }
    @PostMapping("/delete")
    public ResponseEntity delete(@RequestBody Request<String> data){
        if(!Request.isRequest(data))
            throw new BussinessException(ErrorCode.PARAMETER_NULL);
        com.chr.file.model.FileInfo fileInfo =  fileInfoService.getFileInfo(data.getData());
        if (fileInfo ==null)
            throw new BussinessException("文件不存在");
        try {
            FileInfo fileInfo1 = new FileInfo();
            BeanUtils.copyProperties(fileInfo,fileInfo1);
            if(ftpEnable) {
                FtpInfo ftpInfo = new FtpInfo();
                ftpInfo.setPort(port);
                ftpInfo.setUsername(userName);
                ftpInfo.setPassword(password);
                ftpInfo.setHost(host);
                ftpInfo.setTimeOut(timeOut);
                FileOperationUtils.deleteFile(fileInfo1,ftpInfo);
            }else {
                FileOperationUtils.deleteFile(fileInfo1);
            }
            fileInfoService.del(data.getData());
            return ResponseEntity.success();
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }
    }
    private void setHeaders(com.chr.file.model.FileInfo fileName,HttpServletResponse response) throws UnsupportedEncodingException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String fn = sdf.format(new Date())+"_"+ fileName.getFileName();
        // 读取字符编码
        String utf = "UTF-8";
        // 设置响应
        response.setContentType(fileName.getContentType());
        response.setCharacterEncoding(utf);
        response.setHeader("Pragma", "public");
        response.setHeader("Cache-Control", "max-age=30");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fn, utf));
    }
}
