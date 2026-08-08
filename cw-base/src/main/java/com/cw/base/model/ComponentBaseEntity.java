package com.cw.base.model;

import com.chr.base.FactoryBaseEntity;
import com.chr.common.StringUtil;
import com.cw.base.eo.SqlType;
import com.cw.base.utils.TableUtils;

/**
 * @Author: wanghao
 * @Description: NativeBaseEntity
 * @Date: Create in 11:16 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class ComponentBaseEntity extends FactoryBaseEntity {
    public static String getTableName(Class clazz){
        return TableUtils.getTableNameByAnnotation(clazz);
    }

    public static SqlType getSqlType(Class clazz,String type){
        SqlType sqlType = TableUtils.getSqlTypeByAnnotation(clazz);
        if((sqlType==null || sqlType.name().equals(SqlType.MYSQL.name())) && StringUtil.isNoneEmpty(type)){
            if(type.toUpperCase().equals(SqlType.ORACLE.name()))
                sqlType = SqlType.ORACLE;
            if(type.toUpperCase().equals(SqlType.MSSQL.name()))
                sqlType = SqlType.MSSQL;
            if(type.toUpperCase().equals(SqlType.MYSQL.name()))
                sqlType = SqlType.MYSQL;
            if(type.toUpperCase().equals(SqlType.PG.name()))
                sqlType = SqlType.PG;
            if(type.toUpperCase().equals(SqlType.ORACLE11.name()))
                sqlType = SqlType.ORACLE11;
        }
        return sqlType==null?SqlType.MYSQL:sqlType;
    }
}
