package com.cw.base.eo;

import com.chr.common.MyObjectUtils;
import com.chr.common.StringUtil;
import com.chr.common.utils.EnumUtils;

/**
 * @Author: wanghao
 * @Description: SqlInfo
 * @Date: Create in 18:13 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlInfo {
    private String sqlType;
    private String dbname;
    private String dsName;
    private String tableName;
    private String predicate;
    private boolean isAuth;

    public boolean isAuth() {
        return isAuth;
    }

    public void setAuth(boolean auth) {
        isAuth = auth;
    }

    public String getPredicate() {
        return predicate;
    }

    public void setPredicate(String predicate) {
        this.predicate = predicate;
    }

    public String getDbname() {
        return dbname;
    }

    public void setDbname(String dbname) {
        this.dbname = dbname;
    }

    public String getDsName() {
        return dsName;
    }

    public void setDsName(String dsName) {
        this.dsName = dsName;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public SqlType getSqlType() {
//        if(sqlType!=null)
//            return sqlType;
//        return SqlType.MYSQL;
        if(StringUtil.isNoneEmpty(this.sqlType))
            return  EnumUtils.getEnumByName(SqlType.class,this.sqlType);
        return null;
    }

    public void setSqlType(SqlType sqlType) {
        this.sqlType = sqlType.name();
    }
    public void setSqlType(String sqlType) {
        this.sqlType = sqlType;
    }
}
