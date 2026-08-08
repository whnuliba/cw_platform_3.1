package com.cw.base.eo;

import com.chr.common.StringUtil;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Author: wanghao
 * @Description: SqlExcuter
 * @Date: Create in 16:33 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class SqlExecutor {


    public static void setSqlType(Connection connection ,SqlBound sqlBound){
        try {
            String oracle = connection.getMetaData().getDatabaseProductName();
            if(StringUtil.isNoneEmpty(oracle)){
                if(oracle.toUpperCase().equals(SqlString.ORACLE) && sqlBound.getSqlType().name().equals(SqlString.MYSQL)){
                    sqlBound.setSqlType(SqlType.ORACLE);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * 自动创建单表保存
     * @param connection
     * @param sqlBound
     * @return
     */
    public static int executeInsert(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        sqlBound.createInsertSql(sqlBound);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.update(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }

    public static int executeBatchInsert(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        sqlBound.createBatchInsertSql(sqlBound);
        DbHandler dbHandler = DbUtil.getDbHandler();
        List<Object [] > ll =new ArrayList<>();
        sqlBound.getParameters().forEach(c->{
            ll.add((Object[]) c);
        });
        return dbHandler.batchUpdate(connection,sqlBound.getSql(),ll);
    }

    /**
     * 自动创建单表更新
     * @param connection
     * @param sqlBound
     * @return
     */
    public static int executeUpdate(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        sqlBound.createUpdateSql(sqlBound);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.update(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }


    public static int executeDelete(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        sqlBound.createDeleteSql(sqlBound);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.update(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }


    public static List<Map<String,Object>> executeQuery(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        sqlBound.createQuerySql(sqlBound);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.executeQuery(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }

    public static List<Map<String,Object>> executePageQuery(Connection connection ,SqlBound sqlBound,int left,int pageSize){
        setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        sqlBound.createPageQuerySql(sqlBound,left,pageSize);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.executeQuery(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }

    public static int  executePageCountQuery(Connection connection ,SqlBound sqlBound){
        sqlBound.setConnection(connection);
        setSqlType(connection,sqlBound);
        sqlBound.createPageQueryCountSql(sqlBound);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.countQuery(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }

    public static List<Map<String,Object>> executeCustomQuery(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.executeQuery(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }

    /**
     * 用于用户自定义SQL保存
     * @param connection
     * @param sqlBound
     * @return
     */
    public static int executeCustomInsert(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.update(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }

    /**
     * 用于用户自定义SQL更新
     * @param connection
     * @param sqlBound
     * @return
     */
    public static int executeCustomUpdate(Connection connection ,SqlBound sqlBound){
        //setSqlType(connection,sqlBound);
        sqlBound.setConnection(connection);
        DbHandler dbHandler = DbUtil.getDbHandler();
        return dbHandler.update(connection,sqlBound.getSql(),sqlBound.getParameters().toArray());
    }
}
