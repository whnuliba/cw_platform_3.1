package com.chr.jdbc;


import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @Class InitConnection
 * @author: wanghao
 * @Date:2022/3/9 10:05
 * @Version 1.0
 */
@Slf4j
public class InitConnection {
    public static Connection getConnection(String driver,String url,String user,String password){
        try {
            Class.forName(driver);
           return  DriverManager.getConnection(url,user,password);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            log.error("驱动加载错误{}",e);
            return null;
        } catch (SQLException e) {
            log.error("获取连接失败{}",e);
            return null;
        }
    }
}
