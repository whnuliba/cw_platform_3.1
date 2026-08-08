package com.chr.task.controller;

import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.file.FileInfo;
import com.chr.file.FileOperationUtils;
//import com.chr.file.office.WordUtils;
import com.chr.file.storage.FtpInfo;
import com.chr.sso.I18N;
import com.chr.sso.annotation.Anonymous;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;


/**
 * MyTaskDemoController
 * 2022/10/26 14:50
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@RestController
@RequestMapping("mydemo")
public class MyTaskDemoController {
    @PostMapping("guest/upload")
    public ResponseEntity uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        try {
            // 上传并返回新文件名称
            FileInfo fileInfo = new FileInfo();
            String path = "D://temp/";
            fileInfo.setFilePath(path);
            FileOperationUtils.upload(fileInfo,file);
        } catch (Exception e) {
            return ResponseEntity.error("ok");
        }
       return ResponseEntity.success("ok");
    }

    @PostMapping("guest/uploads")
    public ResponseEntity uploadFiles(@RequestParam("files") MultipartFile [] files) throws Exception {
        try {
            // 上传并返回新文件名称
            FileInfo fileInfo = new FileInfo();
            String path = "D://temp/";
            fileInfo.setFilePath(path);
            FileOperationUtils.upload(fileInfo,files);
        } catch (Exception e) {
            return ResponseEntity.error("ok");
        }
        return ResponseEntity.success("ok");
    }

    @PostMapping("guest/uploadFtp")
    public ResponseEntity uploadFtp(@RequestParam("file") MultipartFile file) throws Exception {
        try {
            // 上传并返回新文件名称
            FileInfo fileInfo = new FileInfo();
            String path = "/wanghao/caiqing";
            fileInfo.setFilePath(path);

            FtpInfo ftpInfo = new FtpInfo();
            ftpInfo.setHost("127.0.0.1");
            ftpInfo.setUsername("administrator");
            ftpInfo.setPort(21);
            ftpInfo.setPassword("wh7842659031");
            ftpInfo.setTimeOut(30*10000);
            FileOperationUtils.upload(fileInfo,ftpInfo,file);
        } catch (Exception e) {
            return ResponseEntity.error("ok");
        }
        return ResponseEntity.success("ok");
    }


    @PostMapping("guest/uploadFtps")
    public ResponseEntity uploadFtpS(@RequestParam("files") MultipartFile [] files) throws Exception {
        try {
            // 上传并返回新文件名称
            FileInfo fileInfo = new FileInfo();
            String path = "/杭可科技/MES文档";
            fileInfo.setFilePath(path);

            FtpInfo ftpInfo = new FtpInfo();
            ftpInfo.setHost("127.0.0.1");
            ftpInfo.setUsername("administrator");
            ftpInfo.setPort(21);
            ftpInfo.setPassword("wh7842659031");
            ftpInfo.setTimeOut(30*10000);
            FileOperationUtils.upload(fileInfo,ftpInfo,files);
        } catch (Exception e) {
            return ResponseEntity.error("ok");
        }
        return ResponseEntity.success("ok");
    }

    @GetMapping("guest/download")
    public ResponseEntity downloadFile(HttpServletResponse response) throws IOException {
        OutputStream outputStream = response.getOutputStream();
        FileInfo fileInfo = new FileInfo();
        String path = "D://temp/";
        fileInfo.setFileName("Colors.exe");
        fileInfo.setFilePath(path);
        fileInfo.setFileType("exe");
        fileInfo.setContentType("application/x-msdownload");
        try {
            setHeaders(fileInfo,response);
            FileOperationUtils.download(fileInfo,outputStream);
            outputStream.flush();
            return ResponseEntity.success();

        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }finally {
            outputStream.close();
        }
    }

    @GetMapping("guest/downloadFtp")
    public ResponseEntity downloadFtp(HttpServletResponse response) throws IOException {
        OutputStream outputStream = response.getOutputStream();
        FileInfo fileInfo = new FileInfo();
        String path = "/wanghao/caiqing";
        fileInfo.setFileName("Colors.exe");
        fileInfo.setFilePath(path);
        fileInfo.setFileType("exe");
        fileInfo.setContentType("application/x-msdownload");
        FtpInfo ftpInfo = new FtpInfo();
        ftpInfo.setHost("127.0.0.1");
        ftpInfo.setUsername("administrator");
        ftpInfo.setPort(21);
        ftpInfo.setPassword("wh7842659031");
        ftpInfo.setTimeOut(30*10000);
        try {
            setHeaders(fileInfo,response);
            FileOperationUtils.download(fileInfo,ftpInfo,outputStream);
            outputStream.flush();
            return ResponseEntity.success();
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }finally {
            outputStream.close();
        }
    }



    private void setHeaders(FileInfo fileName,HttpServletResponse response) throws UnsupportedEncodingException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String fn = sdf.format(new Date()) + fileName.getFileName();
        // 读取字符编码
        String utf = "UTF-8";
        // 设置响应
        response.setContentType(fileName.getContentType());
        response.setCharacterEncoding(utf);
        response.setHeader("Pragma", "public");
        response.setHeader("Cache-Control", "max-age=30");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fn, utf));

    }

    @GetMapping("guest/wordToPdf")
    public ResponseEntity test() throws Exception {
        //WordUtils.convertDocxToPdf("C:\\test\\123.docx","C:/temp/test.pdf");
       return ResponseEntity.success();
    }
}
