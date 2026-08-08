package com.chr.file.storage;

import com.chr.file.FileInfo;

import java.io.InputStream;
import java.util.List;

/**
 * MultipartFtpInfo
 * 2022/10/27 9:21
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
public class MultipartFtpInfo {
  private FileInfo fileInfo;

  private FtpInfo ftpInfo;
  private InputStream inputStream;

    public FileInfo getFileInfo() {
        return fileInfo;
    }

    public void setFileInfo(FileInfo fileInfo) {
        this.fileInfo = fileInfo;
    }

    public FtpInfo getFtpInfo() {
        return ftpInfo;
    }

    public void setFtpInfo(FtpInfo ftpInfo) {
        this.ftpInfo = ftpInfo;
    }

    public InputStream getInputStream() {
        return inputStream;
    }

    public void setInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }
}
