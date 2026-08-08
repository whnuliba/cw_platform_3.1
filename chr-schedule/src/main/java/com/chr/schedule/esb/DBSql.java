package com.chr.schedule.esb;

import lombok.Data;

import java.io.Serializable;

/**
 * @Class DBSql
 * @author: wanghao
 * @Date:2022/9/28 15:02
 * @Version 1.0
 */
@Data
public class DBSql implements Serializable {
    private String sql;
    private String sqlType;
    private String tableName;
}
