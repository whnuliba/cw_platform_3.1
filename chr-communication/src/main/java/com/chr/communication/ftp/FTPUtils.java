package com.chr.communication.ftp;

import com.chr.common.exception.BussinessException;
import com.chr.common.utils.LogUtils;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.slf4j.Logger;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * @author wanghao
 * @date 2021/9/11 18:22
 * VERSION 1.0
 */
//@Component
//@ConfigurationProperties(prefix="chr.ftp")
public class FTPUtils {
    private  String host;
    private  String username;
    private  String password;
    private int timeOut;
    private int port = 21;

    private FTPClient ftpClient;

    public FTPUtils(String host, int port, String username, String password,int timeOut) {
        this.host = host;
        this.username = username;
        this.password = password;
        this.port = port;
        try {
            ftpClient = new FTPClient();
            ftpClient.setConnectTimeout(timeOut==0?10000*30:timeOut);//设置连接超时时间
            ftpClient.connect(host, port==0?21:port);// 连接FTP服务器
            boolean result = ftpClient.login(username, password);// 登陆FTP服务器
            ftpClient.setControlEncoding("UTF-8");// 中文支持
            // 设置文件类型为二进制（如果从FTP下载或上传的文件是压缩文件的时候，不进行该设置可能会导致获取的压缩文件解压失败）
            ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);
            ftpClient.enterLocalPassiveMode();//开启被动模式，否则文件上传不成功，也不报错
            if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
                log.info("连接FTP失败，用户名或密码错误。");
                ftpClient.disconnect();
                throw new BussinessException("FTP登录失败");
            } else {
                log.info("FTP连接成功!");
            }
        } catch (Exception e) {
            log.info("登陆FTP失败，请检查FTP相关配置信息是否正确！"+ e);
        }
    }

    public FTPUtils() {
    }

    private Logger log = LogUtils.getInstance(FTPUtils.class);
    /**
     * 登陆FTP并获取FTPClient对象
     * @param host     FTP主机地址
     * @param port     FTP端口
     * @param userName 登录用户名
     * @param password 登录密码
     * @return
     */
    public  FTPClient loginFTP(String host, int port, String userName, String password) {
        FTPClient ftpClient = null;
        try {
            ftpClient = new FTPClient();
            ftpClient.setConnectTimeout(10000*30);//设置连接超时时间
            ftpClient.connect(host, port==0?21:port);// 连接FTP服务器
            ftpClient.login(userName, password);// 登陆FTP服务器
            ftpClient.setControlEncoding("UTF-8");// 中文支持
            // 设置文件类型为二进制（如果从FTP下载或上传的文件是压缩文件的时候，不进行该设置可能会导致获取的压缩文件解压失败）
            ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);
            ftpClient.enterLocalPassiveMode();//开启被动模式，否则文件上传不成功，也不报错
            if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
                log.info("连接FTP失败，用户名或密码错误。");
                ftpClient.disconnect();
            } else {
                log.info("FTP连接成功!");
            }
        } catch (Exception e) {
            log.info("登陆FTP失败，请检查FTP相关配置信息是否正确！"+ e);
            return null;
        }
        return ftpClient;
    }

    public void download(String servicePath, String fileName,OutputStream outputStream){
        InputStream is = null;
        try {
            servicePath = servicePath.replace("\\",File.separator).replace("/",File.separator);
            if(!servicePath.endsWith(File.separator))
                servicePath = servicePath +File.separator;
            ftpClient.enterLocalPassiveMode();
            is = ftpClient.retrieveFileStream(new String((servicePath+fileName).getBytes("GBK"),"iso-8859-1"));// 获取ftp上的文件
            // 文件读取方式一
            if(is ==null)
                throw new RuntimeException("下载文件失败");
            int i;
            byte[] bytes = new byte[1024];
            while ((i = is.read(bytes)) != -1) {
                outputStream.write(bytes, 0, i);
            }
            log.info("FTP文件下载成功！");
        } catch (Exception e) {
            log.error("FTP文件下载失败！" + e);
        } finally {
            try {
                if (is != null) is.close();
            } catch (IOException e) {
                log.error("下载流关闭失败"+e);
            }
        }
    }

    /**
     * 从FTP下载文件到本地
     * @param ftpClient     已经登陆成功的FTPClient
     * @param fileName   FTP上的目标文件路径+文件名称
     * @param localFilePath 下载到本地的文件路径
     * @param servicePath  服务器的上面文件的上层路径
     */
    public  String dowFile(FTPClient ftpClient,String servicePath, String fileName, String localFilePath) {
        InputStream is = null;
        FileOutputStream fos = null;
        try {
            ftpClient.enterLocalPassiveMode();
            is = ftpClient.retrieveFileStream(servicePath+fileName);// 获取ftp上的文件
            fos = new FileOutputStream(new File(localFilePath+fileName));
            // 文件读取方式一
            int i;
            byte[] bytes = new byte[1024];
            while ((i = is.read(bytes)) != -1) {
                fos.write(bytes, 0, i);
            }
            // 文件读取方式二
            //ftpClient.retrieveFile(ftpFilePath, new FileOutputStream(new File(localFilePath)));
            ftpClient.completePendingCommand();
            log.info("FTP文件下载成功！");
        } catch (Exception e) {
            log.error("FTP文件下载失败！" + e);
        } finally {
            try {
                if (fos != null) fos.close();
                if (is != null) is.close();
            } catch (IOException e) {
                log.error("下载流关闭失败"+e);
                return null;
            }
        }
        return localFilePath+fileName;
    }

    /**
     *
     * @param path
     * @param srcFileName
     * @param dirFileName
     * @return
     */
    public boolean rename(String path,String srcFileName,String toPath,String dirFileName) throws IOException {
        ftpClient.setFileType(ftpClient.BINARY_FILE_TYPE);
        createDirectory(toPath);
        changeWorkingDirectory(path);
        ftpClient.enterLocalPassiveMode();
        ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
        return ftpClient.rename(new String(srcFileName.getBytes("GBK"),"iso-8859-1"),new String(dirFileName.getBytes("GBK"),"iso-8859-1"));
    }

    public boolean moveFile(List<String> nameSet,String fromPath,String toPath){
          //name格式：/code/yesdawaTest1.txt 、/code/yesdawaTest2.txt

        if (nameSet != null && nameSet.size() > 0) {
            for (String s : nameSet) {
                try {
                    ftpClient.changeWorkingDirectory(fromPath);
                    ftpClient.enterLocalPassiveMode();
                    ftpClient.setFileType(FTPClient.BINARY_FILE_TYPE);
                    String[] split = s.split("/");
                    String name = "";
                    if (split.length > 0) {
                        name = split[split.length - 1];
                    }
                    boolean rename = ftpClient.rename(name, toPath + name);
                    if (rename) {
                        System.out.println(name + "成功移动到:" + toPath + name);
                    }
                    ftpClient.logout();

                } catch (IOException e) {

                    e.printStackTrace();

                    return false;

                }

            }

        }

        return true;

    }


    /**
     * 从FTP下载文件到本地
     * @param ftpClient     已经登陆成功的FTPClient
     * @param fileName   FTP上的目标文件路径+文件名称
     * @param localFilePath 下载到本地的文件路径
     * @param servicePath  服务器的上面文件的上层路径
     */
    public  File downloadFile(FTPClient ftpClient,String servicePath, String fileName, String localFilePath) {
        String name = dowFile(ftpClient,servicePath,fileName,localFilePath);
        if(name != null && !name.equals(""))  return new File(fileName);
        else  return null;
    }



    /**
     * 上传文件
     * @param serviceDec ftp服务保存地址
     * @param fileName 上传到ftp的文件名
     *  @param originfilename 待上传文件的名称（绝对地址） *
     * @return
     */
    public  boolean uploadFile(String serviceDec, String fileName,String originfilename){
        log.info("开始上传文件");
        try(InputStream input =  new FileInputStream(new File(originfilename))) {
            return uploadFile(serviceDec,fileName,input);
        } catch (FileNotFoundException e) {
            log.error("文件上传失败"+e);
        } catch (IOException e) {
            log.error("文件上传失败"+e);
        }
        return false;
    }

    public void logoutAndClose(){
        try {
            ftpClient.logout();
            if(ftpClient.isConnected())
                ftpClient.disconnect();
        } catch (IOException e) {
            log.error("上传文件失败"+e);
            throw new BussinessException("关闭或登出FTP失败");
        }
    }
    /**
     * 上传文件
     * @param serviceDec ftp服务保存地址
     * @param fileName 上传到ftp的文件名
     * @param inputStream 输入文件流
     * @return
     */
    public  boolean uploadFile(String serviceDec, String fileName,InputStream inputStream){
        boolean result = false;
        try{
            log.info("开始上传文件");
            ftpClient.setFileType(ftpClient.BINARY_FILE_TYPE);
            createDirectory(serviceDec);
            serviceDec = new String(serviceDec.getBytes("GBK"),"iso-8859-1");
            ftpClient.changeWorkingDirectory(serviceDec);
            fileName = new String(fileName.getBytes("GBK"),"iso-8859-1");
            result =  ftpClient.storeFile(fileName, inputStream);
            if(result)
                log.info("上传文件成功");
        }catch (Exception e) {
            log.error("上传文件失败"+e);
        }finally{
            try {
                if(null != inputStream)
                    inputStream.close();
            } catch (IOException e) {
                log.error("上传文件失败"+e);
                return result;
            }
        }
        return result;
    }


    //改变目录路径
    private  boolean changeWorkingDirectory(String directory) {
        boolean flag = true;
        try {
            flag = ftpClient.changeWorkingDirectory(directory);
            if (flag) {
                log.info("进入文件夹" + directory + " 成功！");

            } else {
                log.info("进入文件夹" + directory + " 失败！开始创建文件夹");
            }
        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
        return flag;
    }

    public   boolean createDirectory(String remote) throws IOException {
        boolean success = true;
        remote = remote.replace("\\",File.separator).replace("/",File.separator);
        String directory = remote +File.separator;
        // 如果远程目录不存在，则递归创建远程服务器目录
        if (!directory.equalsIgnoreCase(File.separator) && !changeWorkingDirectory(new String(directory))) {
            int start = 0;
            int end = 0;
            if (directory.startsWith(File.separator)) {
                start = 1;
            } else {
                start = 0;
            }
            end = directory.indexOf(File.separator, start);
            String path = "";
            String paths = "";
            while (true) {
                String subDirectory = new String(remote.substring(start, end).getBytes("GBK"), "iso-8859-1");
                path = path +File.separator + subDirectory;
                if (!existFile(path)) {
                    if (makeDirectory(ftpClient,subDirectory)) {
                        success=  changeWorkingDirectory(subDirectory);
                    } else {
                        log.info("创建目录[" + subDirectory + "]失败");
                        success= changeWorkingDirectory(subDirectory);
                    }
                } else {
                    success=  changeWorkingDirectory(subDirectory);
                }

                paths = paths +File.separator + subDirectory;
                start = end + 1;
                end = directory.indexOf(File.separator, start);
                // 检查所有目录是否创建完毕
                if (end <= start) {
                    break;
                }
            }
        }
        return success;
    }
    

    //创建多层目录文件，如果有ftp服务器已存在该文件，则不创建，如果无，则创建
    public   boolean createDirectory(FTPClient ftpClient,String remote) throws IOException {
        boolean success = true;
        String directory = remote +File.separator;
        // 如果远程目录不存在，则递归创建远程服务器目录
        if (!directory.equalsIgnoreCase(File.separator) && !changeWorkingDirectory(new String(directory))) {
            int start = 0;
            int end = 0;
            if (directory.startsWith(File.separator)) {
                start = 1;
            } else {
                start = 0;
            }
            end = directory.indexOf(File.separator, start);
            String path = "";
            String paths = "";
            while (true) {
                String subDirectory = new String(remote.substring(start, end).getBytes("GBK"), "iso-8859-1");
                path = path +File.separator + subDirectory;
                if (!existFile(path)) {
                    if (makeDirectory(ftpClient,subDirectory)) {
                        changeWorkingDirectory(subDirectory);
                    } else {
                        log.info("创建目录[" + subDirectory + "]失败");
                        changeWorkingDirectory(subDirectory);
                    }
                } else {
                    changeWorkingDirectory(subDirectory);
                }

                paths = paths +File.separator + subDirectory;
                start = end + 1;
                end = directory.indexOf(File.separator, start);
                // 检查所有目录是否创建完毕
                if (end <= start) {
                    break;
                }
            }
        }
        return success;
    }

    //判断ftp服务器文件是否存在
    public  boolean existFile(String path) throws IOException {
        boolean flag = false;
        FTPFile[] ftpFileArr = ftpClient.listFiles(path);
        if (ftpFileArr.length > 0) {
            flag = true;
        }
        return flag;
    }

    public  boolean existFile(String path,String fileName) throws IOException {
        boolean flag = false;
        ftpClient.changeWorkingDirectory(new String(path.getBytes("GBK"),"iso-8859-1"));
        FTPFile[] ftpFileArr = ftpClient.listFiles(new String(fileName.getBytes("GBK"),"iso-8859-1"));
        if (ftpFileArr.length > 0) {
            flag = true;
        }
        return flag;
    }
    //创建目录
    private  boolean makeDirectory(FTPClient ftpClient,String dir) {
        boolean flag = true;
        try {
            flag = ftpClient.makeDirectory(dir);
            if (flag) {
                log.info("创建文件夹" + dir + " 成功！");

            } else {
                log.info("创建文件夹" + dir + " 失败！");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }

    /**
     * 获取FTP某一特定目录下的所有文件名称
     * @param ftpDirPath    FTP上的目标文件路径
     */
    public List<String> getFileNameList(String ftpDirPath) {
        List<String> list = new ArrayList();
        try {
            if (ftpDirPath.startsWith("/") && ftpDirPath.endsWith("/")) {
                // 通过提供的文件路径获取FTPFile对象列表
                FTPFile[] files = ftpClient.listFiles(ftpDirPath);
                // 遍历文件列表，打印出文件名称
                for (int i = 0; i < files.length; i++) {
                    FTPFile ftpFile = files[i];
                    // 此处只打印文件，未遍历子目录（如果需要遍历，加上递归逻辑即可）
                    if (ftpFile.isFile()) {
//                        log.info(ftpDirPath + ftpFile.getName());
                        list.add(ftpFile.getName());
                    }
                }
                log.info("当前FTP路径可用");
            } else {
                log.info("当前FTP路径不可用");
            }
        } catch (IOException e) {
            log.error("错误"+e);
        }
        return list;
    }

    /**
     * 获取到服务器文件夹里面最新创建的文件名称
     * @param ftpDirPath 文件路径
     * @return fileName
     */
    public String getNewFile(String ftpDirPath) throws Exception {
        if (ftpDirPath.startsWith("/") && ftpDirPath.endsWith("/")) {
            // 通过提供的文件路径获取FTPFile对象列表
            FTPFile[] files = ftpClient.listFiles(ftpDirPath);
            if(files == null)throw new Exception("文件数组为空");
            Arrays.sort(files, new Comparator<FTPFile>() {
                public int compare(FTPFile f1, FTPFile f2) {
                    return f1.getTimestamp().compareTo(f2.getTimestamp());
                }
                public boolean equals(Object obj) {
                    return true;
                }
            });
            return ftpDirPath+"/"+files[files.length-1].getName();
        }else throw new Exception("文件夹路径错误！");
    }
}

