package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;

/**
 * @Class EsbDataSource
 * @author: wanghao
 * @Date:2022/9/26 11:15
 * @Version 1.0
 */
@Data
public class EsbDataSource implements Serializable {
    private String user;
    private String driver;
    private String url;
    private String database;
    private String password;
    private boolean pool;
    private String poolKey;
    private String tableName;
}
