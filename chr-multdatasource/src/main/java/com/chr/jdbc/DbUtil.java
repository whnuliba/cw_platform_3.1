package com.chr.jdbc;

/**
 * @Class DbUtil
 * @author: wanghao
 * @Date:2022/3/8 9:13
 * @Version 1.0
 */
public class DbUtil {
    public static DbHandler getDbHandler(){
        return new DefaultsDbHandlerImpl();
    }
}
