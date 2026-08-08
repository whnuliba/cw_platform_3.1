package com.chr.file.storage;

import lombok.Data;

/**
 * FtpInfo
 * 2022/10/26 12:36
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * chr-platform
 */
@Data
public class FtpInfo {
    private  String host;
    private  String username;
    private  String password;
    private int timeOut;
    private int port;
}
